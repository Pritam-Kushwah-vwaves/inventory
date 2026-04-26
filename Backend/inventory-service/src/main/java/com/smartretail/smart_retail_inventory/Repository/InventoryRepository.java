package com.smartretail.smart_retail_inventory.Repository;

import com.smartretail.smart_retail_inventory.Model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Inventory entity operations.
 */
@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProduct_IdAndLocation_Id(Long productId, Long locationId);

    List<Inventory> findByProduct_Id(Long productId);

    List<Inventory> findByLocation_Id(Long locationId);

    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand <= i.reorderPoint")
    List<Inventory> findLowStockItems();

    @Query("SELECT i FROM Inventory i WHERE i.location.id = :locationId " +
            "AND i.quantityOnHand <= i.reorderPoint")
    List<Inventory> findLowStockItemsByLocation(@Param("locationId") Long locationId);

    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand = 0")
    List<Inventory> findOutOfStockItems();

    @Query("SELECT i FROM Inventory i WHERE i.location.id = :locationId " +
            "AND i.quantityOnHand = 0")
    List<Inventory> findOutOfStockItemsByLocation(@Param("locationId") Long locationId);

    @Query("SELECT i FROM Inventory i WHERE i.quantityOnHand > i.maximumStockLevel")
    List<Inventory> findOverstockedItems();

    @Query("SELECT COALESCE(SUM(i.quantityOnHand), 0) FROM Inventory i WHERE i.product.id = :productId")
    Integer getTotalStockByProduct(@Param("productId") Long productId);

    @Query("SELECT i FROM Inventory i WHERE i.product.category = :category " +
            "ORDER BY i.quantityOnHand ASC")
    List<Inventory> findInventoryByCategory(@Param("category") String category);

    @Query("SELECT COUNT(i) FROM Inventory i WHERE i.quantityOnHand <= i.reorderPoint")
    Long countLowStockItems();

    /**
     * Still low stock and a notification was sent before {@code beforeTime}, so a reminder may be due.
     */
    @Query("SELECT DISTINCT i FROM Inventory i JOIN FETCH i.product JOIN FETCH i.location "
            + "WHERE i.quantityOnHand <= i.reorderPoint "
            + "AND i.lastLowStockNotifiedAt IS NOT NULL "
            + "AND i.lastLowStockNotifiedAt < :beforeTime")
    List<Inventory> findLowStockNeedingReminder(@Param("beforeTime") LocalDateTime beforeTime);

    @Query("SELECT COALESCE(SUM(i.quantityOnHand * i.product.price), 0) FROM Inventory i " +
            "WHERE i.location.id = :locationId")
    BigDecimal calculateInventoryValueByLocation(@Param("locationId") Long locationId);
}