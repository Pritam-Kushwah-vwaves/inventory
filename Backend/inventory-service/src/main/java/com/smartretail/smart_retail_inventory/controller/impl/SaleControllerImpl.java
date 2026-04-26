package com.smartretail.smart_retail_inventory.controller.impl;

import com.smartretail.smart_retail_inventory.Model.Sale;
import com.smartretail.smart_retail_inventory.controller.SaleController;
import com.smartretail.smart_retail_inventory.Service.SaleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for Sales management.
 */
@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Sales Management", description = "APIs for managing sales and sales data")
@CrossOrigin(origins = "*")
public class SaleControllerImpl implements SaleController {

    private final SaleService saleService;

    @Override
    public ResponseEntity<Sale> createSale(Sale sale) {
        log.info("REST request to create sale: {}", sale.getSaleNumber());
        Sale created = saleService.createSale(sale);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Sale> updateSale(Long id, Sale sale) {
        log.info("REST request to update sale with ID: {}", id);
        Sale updated = saleService.updateSale(id, sale);
        return ResponseEntity.ok(updated);
    }

    @Override
    public ResponseEntity<Sale> getSaleById(Long id) {
        return saleService.getSaleById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Sale> getSaleByNumber(String saleNumber) {
        return saleService.getSaleByNumber(saleNumber)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<Sale>> getAllSales() {
        return ResponseEntity.ok(saleService.getAllSales());
    }

    @Override
    public ResponseEntity<List<Sale>> getSalesByLocation(Long locationId) {
        return ResponseEntity.ok(saleService.getSalesByLocation(locationId));
    }

    @Override
    public ResponseEntity<List<Sale>> getSalesByStatus(Sale.SaleStatus status) {
        return ResponseEntity.ok(saleService.getSalesByStatus(status));
    }

    @Override
    public ResponseEntity<List<Sale>> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        return ResponseEntity.ok(saleService.getSalesByDateRange(startDate, endDate));
    }

    @Override
    public ResponseEntity<List<Sale>> getSalesByLocationAndDateRange(Long locationId, LocalDate startDate,
                                                                     LocalDate endDate) {
        return ResponseEntity.ok(saleService.getSalesByLocationAndDateRange(locationId, startDate, endDate));
    }

    @Override
    public ResponseEntity<BigDecimal> getTotalSalesRevenue(LocalDate startDate, LocalDate endDate) {
        return ResponseEntity.ok(saleService.getTotalSalesRevenue(startDate, endDate));
    }

    @Override
    public ResponseEntity<BigDecimal> getTotalSalesRevenueByLocation(Long locationId, LocalDate startDate,
                                                                     LocalDate endDate) {
        return ResponseEntity.ok(saleService.getTotalSalesRevenueByLocation(locationId, startDate, endDate));
    }

    @Override
    public ResponseEntity<Void> deleteSale(Long id) {
        saleService.deleteSale(id);
        return ResponseEntity.noContent().build();
    }
}
