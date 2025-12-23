package ru.staraks.clothingstore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.staraks.clothingstore.dto.OrderDto;  // Новый импорт для DTO
import ru.staraks.clothingstore.entity.User;
import ru.staraks.clothingstore.repository.UserRepository;
import ru.staraks.clothingstore.service.OrderService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;  // Для извлечения userId из email (из токена)

    // Новый: Получить корзину (PENDING order с деталями)
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    @GetMapping("/client/cart")
    public ResponseEntity<OrderDto> getCart(Authentication auth) {
        String email = auth.getName();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(null);
        }
        Long userId = userOpt.get().getId();
        OrderDto cart = orderService.getCart(userId);
        if (cart == null) {
            return ResponseEntity.ok(null);  // Пустая корзина
        }
        return ResponseEntity.ok(cart);
    }

    // Новый: Удалить из корзины
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    @DeleteMapping("/client/cart/remove")
    public ResponseEntity<String> removeFromCart(Authentication auth, @RequestParam Long orderDetailId) {
        String email = auth.getName();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body("User not found");
        }
        Long userId = userOpt.get().getId();
        orderService.removeFromCart(orderDetailId, userId);
        return ResponseEntity.ok("Removed from cart");
    }

    // FT4: Добавление в корзину (клиентам + админам)
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")  // Фикс: hasAnyRole — ADMIN тоже может
    @PostMapping("/client/cart/add")
    public ResponseEntity<String> addToCart(Authentication auth, @RequestParam Long productSizeId, @RequestParam Integer quantity) {
        // Извлечь email из токена (JWT) — используем auth
        String email = auth.getName();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body("User not found");
        }
        Long userId = userOpt.get().getId();
        orderService.addToCart(userId, productSizeId, quantity);
        return ResponseEntity.ok("Added to cart");
    }

    // FT5: Оформление заказа (клиентам + админам)
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")  // Фикс: hasAnyRole
    @PostMapping("/client/checkout")
    public ResponseEntity<OrderDto> placeOrder(Authentication auth, @RequestParam String shippingAddress) {
        String email = auth.getName();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(null);
        }
        Long userId = userOpt.get().getId();
        OrderDto orderDto = orderService.placeOrder(userId, shippingAddress);  // DTO из сервиса
        return ResponseEntity.status(201).body(orderDto);
    }

    // FT6: История заказов (клиентам + админам)
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")  // Фикс: hasAnyRole
    @GetMapping("/client/history")
    public ResponseEntity<List<OrderDto>> getUserOrders(Authentication auth) {
        String email = auth.getName();
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(null);
        }
        Long userId = userOpt.get().getId();
        return ResponseEntity.ok(orderService.getUserOrdersDto(userId));  // DTO из сервиса
    }

    // FT8: Список заказов (только админам)
    @PreAuthorize("hasRole('ADMIN')")  // Оставил как есть
    @GetMapping("/admin")
    public ResponseEntity<List<OrderDto>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrdersDto());  // DTO из сервиса
    }

    // FT8.2: Изменение статуса (только админам)
    @PreAuthorize("hasRole('ADMIN')")  // Оставил как есть
    @PutMapping("/admin/{id}/status")
    public ResponseEntity<OrderDto> updateStatus(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status));  // DTO из сервиса
    }
}