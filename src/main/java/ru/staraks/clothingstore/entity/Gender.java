package ru.staraks.clothingstore.entity;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "gender")
public class Gender {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;  // e.g., "MALE", "FEMALE", "UNISEX"

    @OneToMany(mappedBy = "gender", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<ProductGender> productGenders;

    // Constructors
    public Gender() {}

    public Gender(String name) {
        this.name = name;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Set<ProductGender> getProductGenders() { return productGenders; }
    public void setProductGenders(Set<ProductGender> productGenders) { this.productGenders = productGenders; }
}