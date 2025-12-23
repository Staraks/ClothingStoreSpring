package ru.staraks.clothingstore.OrderTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.staraks.clothingstore.config.SecurityConfig;
import ru.staraks.clothingstore.controller.OrderController;
import ru.staraks.clothingstore.dto.OrderDto;
import ru.staraks.clothingstore.entity.Order;
import ru.staraks.clothingstore.entity.User;
import ru.staraks.clothingstore.repository.UserRepository;
import ru.staraks.clothingstore.security.JwtUtil;
import ru.staraks.clothingstore.service.OrderService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@Import(SecurityConfig.class)
@DisplayName("OrderController: Тесты API")
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private JwtUtil jwtUtil;

    // Добавлено для решения ошибки UnsatisfiedDependencyException
    @MockitoBean
    private UserDetailsService userDetailsService;

    private User mockUser;

    @BeforeEach
    void setUp() {
        mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("user@example.com");
        mockUser.setName("Test User");

        // Мокаем поиск пользователя, так как контроллер вызывает его в каждом методе
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(mockUser));
    }

    // ===================== ТЕСТЫ КОРЗИНЫ =====================

    @Test
    @WithMockUser(username = "user@example.com", roles = "CLIENT")
    @DisplayName("GET /client/cart — Получение корзины")
    void getCart_Success() throws Exception {
        Order order = new Order();
        order.setId(10L);
        order.setUser(mockUser);
        order.setStatus("PENDING");
        order.setTotalAmount(BigDecimal.ZERO);

        when(orderService.getCart(1L)).thenReturn(new OrderDto(order));

        mockMvc.perform(get("/api/orders/client/cart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.userName").value("Test User"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    @DisplayName("POST /client/cart/add — Добавление товара")
    void addToCart_Success() throws Exception {
        mockMvc.perform(post("/api/orders/client/cart/add")
                        .param("productSizeId", "10")
                        .param("quantity", "1")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string("Added to cart"));
    }

    // ===================== ТЕСТЫ ОФОРМЛЕНИЯ =====================

    @Test
    @WithMockUser(roles = "CLIENT")
    @DisplayName("POST /client/checkout — Успешное оформление")
    void placeOrder_Success() throws Exception {
        Order order = new Order();
        order.setId(11L);
        order.setStatus("PLACED");
        order.setShippingAddress("Central St. 1");
        order.setUser(mockUser);

        when(orderService.placeOrder(eq(1L), anyString())).thenReturn(new OrderDto(order));

        mockMvc.perform(post("/api/orders/client/checkout")
                        .param("shippingAddress", "Central St. 1")
                        .with(csrf()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"));
    }

    // ===================== ТЕСТЫ АДМИНА =====================

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /admin — Список всех заказов")
    void getAllOrders_Admin_Success() throws Exception {
        when(orderService.getAllOrdersDto()).thenReturn(List.of());

        mockMvc.perform(get("/api/orders/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    @DisplayName("GET /admin — Отказ в доступе для клиента")
    void getAllOrders_Client_Forbidden() throws Exception {
        mockMvc.perform(get("/api/orders/admin"))
                .andExpect(status().isBadRequest()); // Из-за вашего обработчика Access Denied -> 400
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PUT /admin/{id}/status — Смена статуса заказа")
    void updateStatus_Success() throws Exception {
        Order order = new Order();
        order.setId(20L);
        order.setStatus("SHIPPED");
        order.setUser(mockUser);

        when(orderService.updateOrderStatus(eq(20L), eq("SHIPPED")))
                .thenReturn(new OrderDto(order));

        mockMvc.perform(put("/api/orders/admin/20/status")
                        .param("status", "SHIPPED")
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));
    }
}