package com.smartretail.smart_retail_inventory.controller;

import com.smartretail.smart_retail_inventory.Model.Sale;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface SaleController {

    @PostMapping
    @Operation(summary = "Create a new sale")
    ResponseEntity<Sale> createSale(@Valid @RequestBody Sale sale);

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing sale")
    ResponseEntity<Sale> updateSale(@PathVariable Long id,
                                    @Valid @RequestBody Sale sale);

    @GetMapping("/{id}")
    @Operation(summary = "Get sale by ID")
    ResponseEntity<Sale> getSaleById(@PathVariable Long id);

    @GetMapping("/number/{saleNumber}")
    @Operation(summary = "Get sale by sale number")
    ResponseEntity<Sale> getSaleByNumber(@PathVariable String saleNumber);

    @GetMapping
    @Operation(summary = "Get all sales")
    ResponseEntity<List<Sale>> getAllSales();

    @GetMapping("/location/{locationId}")
    @Operation(summary = "Get sales by location")
    ResponseEntity<List<Sale>> getSalesByLocation(@PathVariable Long locationId);

    @GetMapping("/status/{status}")
    @Operation(summary = "Get sales by status")
    ResponseEntity<List<Sale>> getSalesByStatus(@PathVariable Sale.SaleStatus status);

    @GetMapping("/date-range")
    @Operation(summary = "Get sales by date range")
    ResponseEntity<List<Sale>> getSalesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);

    @GetMapping("/location/{locationId}/date-range")
    @Operation(summary = "Get sales by location and date range")
    ResponseEntity<List<Sale>> getSalesByLocationAndDateRange(
            @PathVariable Long locationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);

    @GetMapping("/revenue")
    @Operation(summary = "Get total sales revenue for date range")
    ResponseEntity<BigDecimal> getTotalSalesRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);

    @GetMapping("/revenue/location/{locationId}")
    @Operation(summary = "Get total sales revenue by location for date range")
    ResponseEntity<BigDecimal> getTotalSalesRevenueByLocation(
            @PathVariable Long locationId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a sale")
    ResponseEntity<Void> deleteSale(@PathVariable Long id);
}