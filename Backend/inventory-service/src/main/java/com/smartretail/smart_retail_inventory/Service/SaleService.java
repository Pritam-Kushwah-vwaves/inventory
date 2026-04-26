package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Sale;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Sale operations.
 */
public interface SaleService {

    Sale createSale(Sale sale);

    Sale updateSale(Long id, Sale sale);

    Optional<Sale> getSaleById(Long id);

    Optional<Sale> getSaleByNumber(String saleNumber);

    List<Sale> getAllSales();

    List<Sale> getSalesByLocation(Long locationId);

    List<Sale> getSalesByStatus(Sale.SaleStatus status);

    List<Sale> getSalesByDateRange(LocalDate startDate, LocalDate endDate);

    List<Sale> getSalesByLocationAndDateRange(Long locationId, LocalDate startDate, LocalDate endDate);

    BigDecimal getTotalSalesRevenue(LocalDate startDate, LocalDate endDate);

    BigDecimal getTotalSalesRevenueByLocation(Long locationId, LocalDate startDate, LocalDate endDate);

    void deleteSale(Long id);

    boolean existsBySaleNumber(String saleNumber);
}
