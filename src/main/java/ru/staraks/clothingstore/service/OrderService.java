package ru.staraks.clothingstore.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.staraks.clothingstore.dto.OrderDto;
import ru.staraks.clothingstore.entity.Order;
import ru.staraks.clothingstore.entity.OrderDetail;
import ru.staraks.clothingstore.entity.ProductSize;
import ru.staraks.clothingstore.entity.User;
import ru.staraks.clothingstore.repository.OrderDetailRepository;
import ru.staraks.clothingstore.repository.OrderRepository;
import ru.staraks.clothingstore.repository.ProductSizeRepository;
import ru.staraks.clothingstore.repository.UserRepository;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductSizeRepository productSizeRepository;

    @Autowired
    private MailService mailService;  // Для FT5.2

    // Новый: Получить корзину (PENDING order с деталями)
    public OrderDto getCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Order> pendingOrders = orderRepository.findByUserAndStatus(user, "PENDING");
        Order pendingOrder = pendingOrders.stream().findFirst().orElse(null);
        if (pendingOrder == null) {
            return null;  // Пустая корзина
        }
        return new OrderDto(pendingOrder);  // DTO с cartItems
    }

    // Новый: Удалить из корзины + удалить заказ, если он стал пустым
    @Transactional
    public void removeFromCart(Long orderDetailId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        OrderDetail detail = orderDetailRepository.findById(orderDetailId)
                .orElseThrow(() -> new RuntimeException("Order detail not found"));

        Order order = detail.getOrder();

        // Проверка: detail принадлежит PENDING order пользователя
        if (!"PENDING".equals(order.getStatus()) || !order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Invalid order detail");
        }

        // 1. Вернуть сток товару
        ProductSize ps = detail.getProductSize();
        ps.setStockQuantity(ps.getStockQuantity() + detail.getQuantity());
        productSizeRepository.save(ps);

        // 2. Удалить OrderDetail
        order.getOrderDetails().remove(detail);
        orderDetailRepository.delete(detail);

        // 3. Обновить totalAmount
        updateOrderTotal(order);

        // 4. КЛЮЧЕВОЕ: Если в заказе больше нет товаров — удаляем сам заказ
        if (order.getOrderDetails().isEmpty()) {
            orderRepository.delete(order);
        } else {
            orderRepository.save(order); // сохраняем обновлённый total
        }
    }

    // FT4: Добавление в корзину
    @Transactional
    public void addToCart(Long userId, Long productSizeId, Integer quantity) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        ProductSize ps = productSizeRepository.findById(productSizeId)
                .orElseThrow(() -> new RuntimeException("Product size not found"));

        // FT10.2: Проверка стока
        if (ps.getStockQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock");
        }

        // Найти/создать pending order
        List<Order> pendingOrders = orderRepository.findByUserAndStatus(user, "PENDING");
        Order pendingOrder = pendingOrders.stream().findFirst().orElse(new Order(user, BigDecimal.ZERO, "PENDING", null));

        // Инициализация orderDetails, если null
        if (pendingOrder.getOrderDetails() == null) {
            pendingOrder.setOrderDetails(new HashSet<>());
        }

        if (pendingOrder.getId() == null) {
            pendingOrder = orderRepository.save(pendingOrder);
        }

        // Добавить/обновить detail
        Optional<OrderDetail> existingDetailOpt = orderDetailRepository.findByOrderIdAndProductSizeId(pendingOrder.getId(), productSizeId);
        OrderDetail detail;
        if (existingDetailOpt.isPresent()) {
            detail = existingDetailOpt.get();
            detail.setQuantity(detail.getQuantity() + quantity);
            orderDetailRepository.save(detail);
            pendingOrder.getOrderDetails().add(detail);
        } else {
            detail = new OrderDetail(pendingOrder, ps, ps.getProduct().getPrice(), quantity);
            pendingOrder.getOrderDetails().add(detail);
            orderDetailRepository.save(detail);
        }

        // Обновить total и сток
        updateOrderTotal(pendingOrder);
        ps.setStockQuantity(ps.getStockQuantity() - quantity);
        productSizeRepository.save(ps);

        // Финальный save
        orderRepository.save(pendingOrder);
    }

    // FT5: Оформление заказа
    @Transactional
    public OrderDto placeOrder(Long userId, String shippingAddress) {
        // FT5.1: Запрос адреса
        if (shippingAddress == null || shippingAddress.isEmpty()) {
            throw new IllegalArgumentException("Shipping address is required");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> pendingOrders = orderRepository.findByUserAndStatus(user, "PENDING");
        Order pendingOrder = pendingOrders.stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No items in cart"));

        // Инициализация, если null
        if (pendingOrder.getOrderDetails() == null) {
            pendingOrder.setOrderDetails(new HashSet<>());
        }

        pendingOrder.setShippingAddress(shippingAddress);
        // ИЗМЕНЕНО: после оформления — статус "PLACED" (оформлен, ждёт обработки админом)
        pendingOrder.setStatus("PLACED");

        Order savedOrder = orderRepository.save(pendingOrder);

        // FT5.2: Email подтверждение
        try {
            mailService.sendOrderConfirmation(user.getEmail(), savedOrder);
        } catch (Exception e) {
            System.err.println("Failed to send order confirmation email: " + e.getMessage());
        }

        return new OrderDto(savedOrder);
    }

    private void updateOrderTotal(Order order) {
        Set<OrderDetail> details = order.getOrderDetails();
        if (details == null) {
            details = new HashSet<>();
            order.setOrderDetails(details);
        }
        BigDecimal total = details.stream()
                .map(od -> od.getPrice().multiply(new BigDecimal(od.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        order.setTotalAmount(total);
        orderRepository.save(order);
    }

    // FT6: История заказов — ТОЛЬКО оформленные (исключаем корзину PENDING)
    public List<OrderDto> getUserOrdersDto(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUser(user).stream()
                .filter(order -> !"PENDING".equals(order.getStatus())) // ← корзина не попадает в историю
                .map(OrderDto::new)
                .collect(Collectors.toList());
    }

    // Internal версия (entity)
    public List<Order> getUserOrders(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return orderRepository.findByUser(user);
    }

    // FT8: Управление заказами (админ)
    public List<OrderDto> getAllOrdersDto() {
        return orderRepository.findAll().stream()
                .map(OrderDto::new)
                .collect(Collectors.toList());
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional
    public OrderDto updateOrderStatus(Long orderId, String newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getOrderDetails() == null) {
            order.setOrderDetails(new HashSet<>());
        }

        order.setStatus(newStatus);
        Order savedOrder = orderRepository.save(order);
        return new OrderDto(savedOrder);
    }
}