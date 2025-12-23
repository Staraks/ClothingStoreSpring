package ru.staraks.clothingstore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.staraks.clothingstore.entity.OrderDetail;
import java.util.Optional;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    @Query("SELECT od FROM OrderDetail od WHERE od.order.id = :orderId AND od.productSize.id = :productSizeId")
    Optional<OrderDetail> findByOrderIdAndProductSizeId(@Param("orderId") Long orderId, @Param("productSizeId") Long productSizeId);
}