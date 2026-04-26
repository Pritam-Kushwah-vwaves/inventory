package com.smartretail.smart_retail_inventory.Repository;

import com.smartretail.smart_retail_inventory.Model.SalesItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for SalesItem entity operations.
 */
@Repository
public interface SalesItemRepository extends JpaRepository<SalesItem, Long> {

    List<SalesItem> findBySale_Id(Long saleId);

    List<SalesItem> findByProduct_Id(Long productId);

    @Query("SELECT si FROM SalesItem si " +
            "WHERE si.sale.saleDate BETWEEN :startDate AND :endDate " +
            "AND si.product.id = :productId")
    List<SalesItem> findSalesByProductAndDateRange(@Param("productId") Long productId,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(si.quantity) FROM SalesItem si " +
            "WHERE si.product.id = :productId " +
            "AND si.sale.saleDate BETWEEN :startDate AND :endDate")
    Integer getTotalSoldQuantityByProduct(@Param("productId") Long productId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    @Query("SELECT si.product.id, si.product.name, SUM(si.quantity), SUM(si.totalPrice) " +
            "FROM SalesItem si " +
            "WHERE si.sale.saleDate BETWEEN :startDate AND :endDate " +
            "GROUP BY si.product.id, si.product.name " +
            "ORDER BY SUM(si.quantity) DESC")
    List<Object[]> findTopSellingProducts(@Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    @Query("SELECT si.product.category, SUM(si.quantity), SUM(si.totalPrice) " +
            "FROM SalesItem si " +
            "WHERE si.sale.saleDate BETWEEN :startDate AND :endDate " +
            "GROUP BY si.product.category " +
            "ORDER BY SUM(si.totalPrice) DESC")
    List<Object[]> findSalesByCategory(@Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate);
}
