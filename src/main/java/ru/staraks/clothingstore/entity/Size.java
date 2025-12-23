package ru.staraks.clothingstore.entity;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "sizes")
public class Size {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "size_name", nullable = false, length = 20)
    private String sizeName;  // e.g., "S", "M", "L"

    @OneToMany(mappedBy = "size", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<ProductSize> productSizes;

    // Constructors
    public Size() {}

    public Size(String sizeName) {
        this.sizeName = sizeName;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSizeName() { return sizeName; }
    public void setSizeName(String sizeName) { this.sizeName = sizeName; }

    public Set<ProductSize> getProductSizes() { return productSizes; }
    public void setProductSizes(Set<ProductSize> productSizes) { this.productSizes = productSizes; }
}