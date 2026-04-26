package com.smartretail.smart_retail_inventory.Repository;

import com.smartretail.smart_retail_inventory.Model.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Sale entity operations.
 */
@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    Optional<Sale> findBySaleNumber(String saleNumber);

    List<Sale> findByLocation_Id(Long locationId);

    List<Sale> findBySaleStatus(Sale.SaleStatus saleStatus);

    List<Sale> findBySaleChannel(Sale.SaleChannel saleChannel);

    @Query("SELECT s FROM Sale s WHERE s.saleDate BETWEEN :startDate AND :endDate " +
            "ORDER BY s.saleDate DESC")
    List<Sale> findSalesByDateRange(@Param("startDate") LocalDate startDate,
                                    @Param("endDate") LocalDate endDate);

    @Query("SELECT s FROM Sale s WHERE s.location.id = :locationId " +
            "AND s.saleDate BETWEEN :startDate AND :endDate")
    List<Sale> findSalesByLocationAndDateRange(@Param("locationId") Long locationId,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(s.grandTotal), 0) FROM Sale s " +
            "WHERE s.saleDate BETWEEN :startDate AND :endDate " +
            "AND s.saleStatus = 'COMPLETED'")
    BigDecimal calculateTotalSalesRevenue(@Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(s.grandTotal), 0) FROM Sale s " +
            "WHERE s.location.id = :locationId " +
            "AND s.saleDate BETWEEN :startDate AND :endDate " +
            "AND s.saleStatus = 'COMPLETED'")
    BigDecimal calculateTotalSalesRevenueByLocation(@Param("locationId") Long locationId,
                                                    @Param("startDate") LocalDate startDate,
                                                    @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(s) FROM Sale s WHERE s.saleDate = :date")
    Long countSalesByDate(@Param("date") LocalDate date);

    @Query("SELECT s FROM Sale s WHERE s.saleDate = :date " +
            "ORDER BY s.createdAt DESC")
    List<Sale> findTodaySales(@Param("date") LocalDate date);

    @Query("SELECT s.saleChannel, COUNT(s), SUM(s.grandTotal) " +
            "FROM Sale s WHERE s.saleDate BETWEEN :startDate AND :endDate " +
            "GROUP BY s.saleChannel")
    List<Object[]> getSalesByChannelReport(@Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    boolean existsBySaleNumber(String saleNumber);
}