// ProductParameter.java — финальная версия
package ru.staraks.clothingstore.entity;

import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "product_parameters")
public class ProductParameter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "color", length = 50)
    private String color;

    @Column(name = "image_path", columnDefinition = "TEXT")
    private String imagePath;

    @OneToMany(
            mappedBy = "parameters",
            fetch = FetchType.LAZY
    )
    private Set<ProductParameterLink> parameterLinks;

    // Конструкторы
    public ProductParameter() {}

    public ProductParameter(String color, String imagePath) {
        this.color = color;
        this.imagePath = imagePath;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public Set<ProductParameterLink> getParameterLinks() {
        return parameterLinks;
    }

    public void setParameterLinks(Set<ProductParameterLink> parameterLinks) {
        this.parameterLinks = parameterLinks;
    }
}
