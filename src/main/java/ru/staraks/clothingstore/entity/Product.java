// Product.java
package ru.staraks.clothingstore.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "material", length = 255)
    private String material;

    @Column(name = "product_category", length = 255)
    private String productCategory;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "brand", length = 255)
    private String brand;

    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private Set<ProductGender> productGenders = new HashSet<>();

    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private Set<ProductParameterLink> parameterLinks = new HashSet<>();

    @OneToMany(
            mappedBy = "product",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private Set<ProductSize> productSizes = new HashSet<>();

    // Constructors
    public Product() {}

    public Product(String name, String description, String material, String productCategory, BigDecimal price, String brand) {
        this.name = name;
        this.description = description;
        this.material = material;
        this.productCategory = productCategory;
        this.price = price;
        this.brand = brand;
    }

    // Getters and Setters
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

    public Set<ProductGender> getProductGenders() { return productGenders; }
    public void setProductGenders(Set<ProductGender> productGenders) { this.productGenders = productGenders; }

    public Set<ProductParameterLink> getParameterLinks() { return parameterLinks; }
    public void setParameterLinks(Set<ProductParameterLink> parameterLinks) { this.parameterLinks = parameterLinks; }

    public Set<ProductSize> getProductSizes() { return productSizes; }
    public void setProductSizes(Set<ProductSize> productSizes) { this.productSizes = productSizes; }
}