package ru.staraks.clothingstore.OrderTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.staraks.clothingstore.entity.*;
import ru.staraks.clothingstore.repository.*;
import ru.staraks.clothingstore.service.MailService;
import ru.staraks.clothingstore.service.OrderService;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService: Тесты бизнес-логики")
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private OrderDetailRepository orderDetailRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProductSizeRepository productSizeRepository;
    @Mock private MailService mailService;

    @InjectMocks
    private OrderService orderService;

    private User mockUser;
    private ProductSize mockProductSize;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("client@test.com");

        Product product = new Product();
        product.setPrice(new BigDecimal("2000"));

        Size size = new Size("L");

        mockProductSize = new ProductSize();
        mockProductSize.setId(10L);
        mockProductSize.setProduct(product);
        mockProductSize.setStockQuantity(10);
        mockProductSize.setSize(size);
    }

    @Test
    @DisplayName("removeFromCart — Успешный возврат товара и удаление заказа")
    void removeFromCart_Success() {
        Order order = new Order();
        order.setId(100L);
        order.setUser(mockUser);
        order.setStatus("PENDING");
        order.setOrderDetails(new HashSet<>());

        OrderDetail detail = new OrderDetail();
        detail.setId(500L);
        detail.setOrder(order);
        detail.setProductSize(mockProductSize);
        detail.setQuantity(1);

        order.getOrderDetails().add(detail);

        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(orderDetailRepository.findById(500L)).thenReturn(Optional.of(detail));

        orderService.removeFromCart(500L, 1L);

        assertEquals(11, mockProductSize.getStockQuantity());
        verify(orderDetailRepository).delete(detail);
        verify(orderRepository).delete(order);
    }

    @Test
    @DisplayName("placeOrder — Оформление заказа и отправка письма")
    void placeOrder_Success() {
        Order pendingOrder = new Order();
        pendingOrder.setId(100L);
        pendingOrder.setStatus("PENDING");
        pendingOrder.setUser(mockUser);
        pendingOrder.setOrderDetails(new HashSet<>());

        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(orderRepository.findByUserAndStatus(mockUser, "PENDING")).thenReturn(List.of(pendingOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(pendingOrder);

        orderService.placeOrder(1L, "ул. Мира, 1");

        assertEquals("PLACED", pendingOrder.getStatus());
        assertEquals("ул. Мира, 1", pendingOrder.getShippingAddress());
        verify(mailService).sendOrderConfirmation(eq("client@test.com"), any(Order.class));
    }

    @Test
    @DisplayName("addToCart — Ошибка при недостаточном количестве на складе")
    void addToCart_Fail_NoStock() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));
        when(productSizeRepository.findById(10L)).thenReturn(Optional.of(mockProductSize));

        Exception exception = assertThrows(RuntimeException.class, () ->
                orderService.addToCart(1L, 10L, 11)
        );

        assertEquals("Insufficient stock", exception.getMessage());
    }
}