package com.smartretail.smart_retail_inventory.Repository;

import com.smartretail.smart_retail_inventory.Model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Order entity operations.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o WHERE o.orderNumber = :orderNumber")
    Optional<Order> findByOrderNumber(@Param("orderNumber") String orderNumber);

    List<Order> findBySupplier_Id(Long supplierId);

    List<Order> findByOrderStatus(Order.OrderStatus orderStatus);

    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :startDate AND :endDate " +
            "ORDER BY o.orderDate DESC")
    List<Order> findOrdersByDateRange(@Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate);

    @Query("SELECT o FROM Order o WHERE o.supplier.id = :supplierId " +
            "AND o.orderDate BETWEEN :startDate AND :endDate")
    List<Order> findOrdersBySupplierAndDateRange(@Param("supplierId") Long supplierId,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);

    @Query("SELECT o FROM Order o WHERE o.expectedDeliveryDate < :date " +
            "AND o.orderStatus NOT IN ('RECEIVED', 'CANCELLED')")
    List<Order> findOverdueOrders(@Param("date") LocalDate date);

    @Query("SELECT o FROM Order o WHERE o.orderStatus = 'PENDING' " +
            "ORDER BY o.orderDate ASC")
    List<Order> findPendingOrders();

    @Query("SELECT COALESCE(SUM(o.grandTotal), 0) FROM Order o " +
            "WHERE o.orderDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTotalOrderValue(@Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderStatus = :status")
    Long countOrdersByStatus(@Param("status") Order.OrderStatus status);

    @Query("SELECT o FROM Order o WHERE o.supplier.id = :supplierId " +
            "ORDER BY o.orderDate DESC")
    List<Order> findRecentOrdersBySupplier(@Param("supplierId") Long supplierId);

    /** Equality on non-null column only; call only with non-blank {@code orderNumber}. */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderNumber = :orderNumber")
    long countByOrderNumber(@Param("orderNumber") String orderNumber);
}