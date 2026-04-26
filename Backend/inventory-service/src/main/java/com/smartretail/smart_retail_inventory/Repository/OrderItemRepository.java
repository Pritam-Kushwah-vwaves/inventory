package com.smartretail.smart_retail_inventory.Repository;

import com.smartretail.smart_retail_inventory.Model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for OrderItem entity operations.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrder_Id(Long orderId);

    List<OrderItem> findByProduct_Id(Long productId);

    @Query("SELECT oi FROM OrderItem oi WHERE oi.quantityReceived < oi.quantityOrdered")
    List<OrderItem> findPartiallyReceivedItems();

    @Query("SELECT oi FROM OrderItem oi WHERE oi.order.id = :orderId " +
            "AND oi.quantityReceived < oi.quantityOrdered")
    List<OrderItem> findPendingItemsByOrder(@Param("orderId") Long orderId);

    @Query("SELECT SUM(oi.quantityOrdered) FROM OrderItem oi " +
            "WHERE oi.product.id = :productId")
    Integer getTotalOrderedQuantityByProduct(@Param("productId") Long productId);
}
