package ru.staraks.clothingstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.staraks.clothingstore.entity.ProductParameterLink;

@Repository
public interface ProductParameterLinkRepository extends JpaRepository<ProductParameterLink, Long> {

    // Считает, сколько связей осталось у конкретного параметра
    long countByParametersId(Long parametersId);
}
