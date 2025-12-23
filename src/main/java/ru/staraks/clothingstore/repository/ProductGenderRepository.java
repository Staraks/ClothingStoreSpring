package ru.staraks.clothingstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.staraks.clothingstore.entity.ProductGender;

@Repository
public interface ProductGenderRepository extends JpaRepository<ProductGender, Long> {
}