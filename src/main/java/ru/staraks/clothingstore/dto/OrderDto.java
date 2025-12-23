package ru.staraks.clothingstore.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class OrderDto {
    private Long id;
    private LocalDateTime date;
    private BigDecimal totalAmount;
    private String status;
    private String shippingAddress;

    @JsonProperty("itemsCount")
    private Integer itemsCount;

    @JsonProperty("userName")
    private String userName;

    // Только для корзины (PENDING)
    @JsonProperty("cartItems")
    private List<CartItemDto> cartItems;

    // Только для истории и завершённых заказов
    @JsonProperty("orderItems")
    private List<CartItemDto> orderItems;

    public OrderDto(ru.staraks.clothingstore.entity.Order order) {
        this.id = order.getId();
        this.date = order.getDate();
        this.totalAmount = order.getTotalAmount();
        this.status = order.getStatus();
        this.shippingAddress = order.getShippingAddress();

        Set<ru.staraks.clothingstore.entity.OrderDetail> details = order.getOrderDetails();
        if (details == null) {
            this.itemsCount = 0;
            this.cartItems = List.of();
            this.orderItems = List.of();
        } else {
            this.itemsCount = details.size();

            List<CartItemDto> itemDtos = details.stream()
                    .map(CartItemDto::new)
                    .collect(Collectors.toList());

            // Если это корзина — кладём в cartItems
            if ("PENDING".equals(order.getStatus())) {
                this.cartItems = itemDtos;
                this.orderItems = List.of(); // или null, если хочешь
            } else {
                // Для всех остальных (история, оформленные) — в orderItems
                this.cartItems = List.of();
                this.orderItems = itemDtos;
            }
        }

        ru.staraks.clothingstore.entity.User user = order.getUser();
        this.userName = (user != null) ? user.getName() : "Unknown";
    }

    // Геттеры
    public Long getId() { return id; }
    public LocalDateTime getDate() { return date; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public String getShippingAddress() { return shippingAddress; }
    public Integer getItemsCount() { return itemsCount; }
    public String getUserName() { return userName; }
    public List<CartItemDto> getCartItems() { return cartItems; }
    public List<CartItemDto> getOrderItems() { return orderItems; }

    // Сеттеры (если нужны)
    public void setCartItems(List<CartItemDto> cartItems) { this.cartItems = cartItems; }
    public void setOrderItems(List<CartItemDto> orderItems) { this.orderItems = orderItems; }
}