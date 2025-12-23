package ru.staraks.clothingstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.staraks.clothingstore.dto.OrderReportRow;
import ru.staraks.clothingstore.entity.Order;
import ru.staraks.clothingstore.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // История заказов пользователя (ФТ6)
    List<Order> findByUser(User user);

    // Корзина (PENDING заказы)
    List<Order> findByUserAndStatus(User user, String status);

    // ================= ОТЧЁТЫ =================

    // Общая выручка за период (FT9.1)
    @Query("""
            SELECT SUM(o.totalAmount)
            FROM Order o
            WHERE o.date BETWEEN :from AND :to
            """)
    BigDecimal getTotalRevenueBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // Количество заказов за период (FT9.3)
    @Query("""
            SELECT COUNT(o)
            FROM Order o
            WHERE o.date BETWEEN :from AND :to
            """)
    Long getOrderCountBetween(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // Детальный список заказов для Excel-отчёта
    @Query("""
            SELECT new ru.staraks.clothingstore.dto.OrderReportRow(
                o.id,
                o.date,
                COALESCE(u.name, 'Гость'),
                o.status,
                o.totalAmount
            )
            FROM Order o
            LEFT JOIN o.user u
            WHERE o.date BETWEEN :from AND :to
            ORDER BY o.date ASC
            """)
    List<OrderReportRow> findOrdersForReport(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // Заказы по статусу (FT8.2)
    List<Order> findByStatus(String status);
}
