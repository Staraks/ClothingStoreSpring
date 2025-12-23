package ru.staraks.clothingstore.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "product_gender")
public class ProductGender {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gender_id", nullable = false)
    private Gender gender;

    // Constructors
    public ProductGender() {}

    public ProductGender(Product product, Gender gender) {
        this.product = product;
        this.gender = gender;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
}