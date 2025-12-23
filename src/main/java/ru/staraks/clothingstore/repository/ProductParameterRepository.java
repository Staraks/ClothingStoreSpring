package ru.staraks.clothingstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.staraks.clothingstore.entity.ProductParameter;
import java.util.List;

@Repository
public interface ProductParameterRepository extends JpaRepository<ProductParameter, Long> {
    List<ProductParameter> findByColor(String color);  // Для фильтра по цвету, если нужно
}