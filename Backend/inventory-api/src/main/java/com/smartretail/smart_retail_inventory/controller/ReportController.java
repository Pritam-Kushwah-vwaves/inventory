package com.smartretail.smart_retail_inventory.controller;

import com.smartretail.smart_retail_inventory.Model.Inventory;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportController {

    @GetMapping("/reorder-suggestions")
    @Operation(summary = "Get items below reorder point (stock replenishment suggestions)")
    ResponseEntity<List<Inventory>> getReorderSuggestions(
            @RequestParam(required = false) Long locationId);

    @GetMapping("/out-of-stock")
    @Operation(summary = "Get out-of-stock items")
    ResponseEntity<List<Inventory>> getOutOfStock(
            @RequestParam(required = false) Long locationId);

    @GetMapping("/low-stock-count")
    @Operation(summary = "Count of low-stock items")
    ResponseEntity<Long> getLowStockCount();

    @GetMapping("/procurement-summary")
    @Operation(summary = "Procurement summary: order counts by status and total value for date range")
    ResponseEntity<Map<String, Object>> getProcurementSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);

    @GetMapping("/sales-summary")
    @Operation(summary = "Sales summary: total revenue for date range, optionally by location")
    ResponseEntity<Map<String, Object>> getSalesSummary(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,

            @RequestParam(required = false) Long locationId);

    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard summary: key counts and metrics for store/warehouse managers")
    ResponseEntity<Map<String, Object>> getDashboard();
}