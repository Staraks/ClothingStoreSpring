package ru.staraks.clothingstore.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "link_product_param")
public class ProductParameterLink {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parameters_id", nullable = false)
    private ProductParameter parameters;

    public ProductParameterLink() {}

    public ProductParameterLink(Product product, ProductParameter parameters) {
        this.product = product;
        this.parameters = parameters;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public ProductParameter getParameters() { return parameters; }
    public void setParameters(ProductParameter parameters) { this.parameters = parameters; }
}