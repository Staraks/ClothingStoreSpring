// CartItemDto.java (обновлённый, с orderDetailId)
package ru.staraks.clothingstore.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

// DTO для элемента корзины (детали из OrderDetail + Product)
public class CartItemDto {
    @JsonProperty("orderDetailId")  // ID детали заказа для удаления
    private Long orderDetailId;

    @JsonProperty("productName")
    private String productName;

    @JsonProperty("productId")
    private Long productId;

    @JsonProperty("sizeName")
    private String sizeName;

    @JsonProperty("quantity")
    private Integer quantity;

    @JsonProperty("price")
    private BigDecimal price;

    @JsonProperty("imagePath")
    private String imagePath;  // Для отображения в корзине

    // Конструктор: Маппинг из OrderDetail + Product
    public CartItemDto(ru.staraks.clothingstore.entity.OrderDetail detail) {
        this.orderDetailId = detail.getId();  // ID детали
        this.productId = detail.getProductSize().getProduct().getId();
        this.productName = detail.getProductSize().getProduct().getName();
        this.sizeName = detail.getProductSize().getSize().getSizeName();
        this.quantity = detail.getQuantity();
        this.price = detail.getPrice();
        // Изображение: первое из параметров продукта
        this.imagePath = detail.getProductSize().getProduct().getParameterLinks().stream()
                .map(pl -> pl.getParameters().getImagePath())
                .filter(path -> path != null && !path.isEmpty())
                .findFirst()
                .orElse("default.jpg");
    }

    // Getters/Setters
    public Long getOrderDetailId() { return orderDetailId; }
    public void setOrderDetailId(Long orderDetailId) { this.orderDetailId = orderDetailId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getSizeName() { return sizeName; }
    public void setSizeName(String sizeName) { this.sizeName = sizeName; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}