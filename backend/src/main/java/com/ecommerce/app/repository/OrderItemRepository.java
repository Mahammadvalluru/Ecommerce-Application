package com.ecommerce.app.repository;

import com.ecommerce.app.model.OrderItem;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);

    @Query("SELECT oi.productName, SUM(oi.quantity) as totalQty, SUM(oi.totalPrice) as totalRev FROM OrderItem oi GROUP BY oi.product.id, oi.productName ORDER BY totalQty DESC")
    List<Object[]> findTopSellingProducts(Pageable pageable);
}
