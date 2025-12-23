package ru.staraks.clothingstore.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.staraks.clothingstore.dto.ProductSalesRow;
import ru.staraks.clothingstore.entity.Product;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // ================= КАТАЛОГ =================

    List<Product> findByProductCategory(String category);

    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByBrand(String brand);

    // Топ товаров по продажам (для API, НЕ ДЛЯ ОТЧЁТА)
    @Query("""
            SELECT p
            FROM Product p
            JOIN p.productSizes ps
            JOIN ps.orderDetails od
            JOIN od.order o
            WHERE o.date BETWEEN :from AND :to
            GROUP BY p
            ORDER BY SUM(od.quantity) DESC
            """)
    List<Product> findTopProductsBySales(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // ================= БЕСТСЕЛЛЕРЫ ДЛЯ ГЛАВНОЙ СТРАНИЦЫ =================
    // 4 самых продаваемых товара (исключаем PENDING и CANCELLED)
    @Query("""
            SELECT p
            FROM Product p
            JOIN p.productSizes ps
            JOIN ps.orderDetails od
            JOIN od.order o
            WHERE o.status NOT IN ('PENDING', 'CANCELLED')
            GROUP BY p.id
            ORDER BY SUM(od.quantity) DESC
            """)
    List<Product> findBestsellers(Pageable pageable);

    // ================= ОТЧЁТЫ =================

    // Агрегированный отчёт по продажам товаров (Excel)
    @Query("""
            SELECT new ru.staraks.clothingstore.dto.ProductSalesRow(
                p.name,
                p.productCategory,
                SUM(od.quantity),
                SUM(od.quantity * od.price)
            )
            FROM OrderDetail od
            JOIN od.productSize ps
            JOIN ps.product p
            JOIN od.order o
            WHERE o.date BETWEEN :from AND :to
            GROUP BY p.name, p.productCategory
            ORDER BY SUM(od.quantity) DESC
            """)
    List<ProductSalesRow> getProductSalesReport(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // ================= ФИЛЬТРЫ =================

    // Категории по полу
    @Query("""
            SELECT DISTINCT p.productCategory
            FROM Product p
            JOIN p.productGenders pg
            JOIN pg.gender g
            WHERE g.name = :gender
            ORDER BY p.productCategory ASC
            """)
    List<String> findCategoriesByGender(@Param("gender") String gender);

    // Товары по полу + категории
    @Query("""
            SELECT p
            FROM Product p
            JOIN p.productGenders pg
            JOIN pg.gender g
            WHERE g.name = :gender
              AND LOWER(p.productCategory) = LOWER(:category)
            """)
    List<Product> findByGenderAndCategory(
            @Param("gender") String gender,
            @Param("category") String category
    );

    // Все товары по полу
    @Query("""
            SELECT p
            FROM Product p
            JOIN p.productGenders pg
            JOIN pg.gender g
            WHERE g.name = :gender
            """)
    List<Product> findByGender(@Param("gender") String gender);

    // Товары по полу + бренд
    @Query("""
            SELECT p
            FROM Product p
            JOIN p.productGenders pg
            JOIN pg.gender g
            WHERE g.name = :gender
              AND LOWER(p.brand) = LOWER(:brand)
            """)
    List<Product> findByGenderAndBrand(
            @Param("gender") String gender,
            @Param("brand") String brand
    );

    // Товары по полу + категория + бренд
    @Query("""
            SELECT p
            FROM Product p
            JOIN p.productGenders pg
            JOIN pg.gender g
            WHERE g.name = :gender
              AND LOWER(p.productCategory) = LOWER(:category)
              AND LOWER(p.brand) = LOWER(:brand)
            """)
    List<Product> findByGenderCategoryBrand(
            @Param("gender") String gender,
            @Param("category") String category,
            @Param("brand") String brand
    );

    // Бренды по полу
    @Query("""
            SELECT DISTINCT p.brand
            FROM Product p
            JOIN p.productGenders pg
            JOIN pg.gender g
            WHERE g.name = :gender
              AND p.brand IS NOT NULL
              AND p.brand <> ''
            ORDER BY p.brand ASC
            """)
    List<String> findBrandsByGender(@Param("gender") String gender);

    // Бренды по полу + категории
    @Query("""
            SELECT DISTINCT p.brand
            FROM Product p
            JOIN p.productGenders pg
            JOIN pg.gender g
            WHERE g.name = :gender
              AND LOWER(p.productCategory) = LOWER(:category)
              AND p.brand IS NOT NULL
              AND p.brand <> ''
            ORDER BY p.brand ASC
            """)
    List<String> findBrandsByGenderAndCategory(
            @Param("gender") String gender,
            @Param("category") String category
    );

    // ================= УДАЛЕНИЕ =================

    // Загрузка всех связей перед удалением
    @Query("""
            SELECT p
            FROM Product p
            LEFT JOIN FETCH p.parameterLinks
            LEFT JOIN FETCH p.productGenders
            LEFT JOIN FETCH p.productSizes
            WHERE p.id = :id
            """)
    Optional<Product> findByIdWithRelations(@Param("id") Long id);
}