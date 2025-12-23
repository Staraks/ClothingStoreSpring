package ru.staraks.clothingstore.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private String material;
    private String productCategory;
    private BigDecimal price;
    private String brand;

    @JsonProperty("availableGenders")
    private List<String> availableGenders;

    @JsonProperty("availableColors")
    private List<String> availableColors;

    @JsonProperty("availableSizesWithStock")
    private List<String> availableSizesWithStock;

    @JsonProperty("availableSizes")
    private List<SizeDto> availableSizes;

    @JsonProperty("imagePath")
    private String imagePath;

    // ОБЯЗАТЕЛЬНО: Пустой конструктор для тестов и Jackson
    public ProductDto() {
    }

    // Конструктор: Маппинг из Entity
    public ProductDto(ru.staraks.clothingstore.entity.Product product) {
        this.id = product.getId();
        this.name = product.getName();
        this.description = product.getDescription();
        this.material = product.getMaterial();
        this.productCategory = product.getProductCategory();
        this.price = product.getPrice();
        this.brand = product.getBrand();

        this.availableGenders = product.getProductGenders().stream()
                .map(pg -> pg.getGender().getName())
                .collect(Collectors.toList());

        this.availableColors = product.getParameterLinks().stream()
                .map(pl -> pl.getParameters().getColor())
                .filter(c -> c != null && !c.isEmpty())
                .distinct()
                .collect(Collectors.toList());

        this.availableSizes = product.getProductSizes().stream()
                .map(ps -> new SizeDto(ps.getId(), ps.getSize().getSizeName(), ps.getStockQuantity()))
                .collect(Collectors.toList());

        this.availableSizesWithStock = this.availableSizes.stream()
                .filter(s -> s.getStock() > 0)
                .map(s -> s.getName() + " (" + s.getStock() + " шт.)")
                .collect(Collectors.toList());

        this.imagePath = product.getParameterLinks().stream()
                .map(pl -> pl.getParameters().getImagePath())
                .filter(path -> path != null && !path.isEmpty())
                .findFirst()
                .orElse("default.jpg");  // Заглушка, если нет
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public String getProductCategory() { return productCategory; }
    public void setProductCategory(String productCategory) { this.productCategory = productCategory; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public List<String> getAvailableGenders() { return availableGenders; }
    public void setAvailableGenders(List<String> availableGenders) { this.availableGenders = availableGenders; }

    public List<String> getAvailableColors() { return availableColors; }
    public void setAvailableColors(List<String> availableColors) { this.availableColors = availableColors; }

    public List<String> getAvailableSizesWithStock() { return availableSizesWithStock; }
    public void setAvailableSizesWithStock(List<String> availableSizesWithStock) { this.availableSizesWithStock = availableSizesWithStock; }

    public List<SizeDto> getAvailableSizes() { return availableSizes; }
    public void setAvailableSizes(List<SizeDto> availableSizes) { this.availableSizes = availableSizes; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}