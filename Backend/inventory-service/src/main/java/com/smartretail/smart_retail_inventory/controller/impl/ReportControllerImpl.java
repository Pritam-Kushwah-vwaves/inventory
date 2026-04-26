package com.smartretail.smart_retail_inventory.controller.impl;

import com.smartretail.smart_retail_inventory.Model.Inventory;
import com.smartretail.smart_retail_inventory.Model.Order;
import com.smartretail.smart_retail_inventory.controller.ReportController;
import com.smartretail.smart_retail_inventory.Service.InventoryService;
import com.smartretail.smart_retail_inventory.Service.OrderService;
import com.smartretail.smart_retail_inventory.Service.SaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for reporting: reorder suggestions, stock levels, procurement and sales summary.
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Reports", description = "APIs for reorder suggestions, stock levels, and performance reports")
@CrossOrigin(origins = "*")
public class ReportControllerImpl implements ReportController {

    private final InventoryService inventoryService;
    private final OrderService orderService;
    private final SaleService saleService;

    @Override
    public ResponseEntity<List<Inventory>> getReorderSuggestions(Long locationId) {
        List<Inventory> items = locationId != null
                ? inventoryService.getLowStockItemsByLocation(locationId)
                : inventoryService.getLowStockItems();
        return ResponseEntity.ok(items);
    }

    @Override
    public ResponseEntity<List<Inventory>> getOutOfStock(Long locationId) {
        List<Inventory> items = inventoryService.getOutOfStockItems();
        if (locationId != null) {
            items = items.stream()
                    .filter(inv -> inv.getLocation().getId().equals(locationId))
                    .toList();
        }
        return ResponseEntity.ok(items);
    }

    @GetMapping("/low-stock-count")
    @Operation(summary = "Count of low-stock items")
    public ResponseEntity<Long> getLowStockCount() {
        return ResponseEntity.ok(inventoryService.countLowStockItems());
    }

    @GetMapping("/procurement-summary")
    @Operation(summary = "Procurement summary: order counts by status and total value for date range")
    public ResponseEntity<Map<String, Object>> getProcurementSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        long pending = orderService.countOrdersByStatus(Order.OrderStatus.PENDING);
        BigDecimal totalOrderValue = orderService.getTotalOrderValue(start, end);
        List<Order> overdue = orderService.getOverdueOrders();

        Map<String, Object> summary = new HashMap<>();
        summary.put("startDate", start);
        summary.put("endDate", end);
        summary.put("pendingOrdersCount", pending);
        summary.put("totalOrderValue", totalOrderValue);
        summary.put("overdueOrdersCount", overdue.size());
        summary.put("overdueOrders", overdue);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/sales-summary")
    @Operation(summary = "Sales summary: total revenue for date range, optionally by location")
    public ResponseEntity<Map<String, Object>> getSalesSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long locationId) {
        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        BigDecimal revenue = locationId != null
                ? saleService.getTotalSalesRevenueByLocation(locationId, start, end)
                : saleService.getTotalSalesRevenue(start, end);

        Map<String, Object> summary = new HashMap<>();
        summary.put("startDate", start);
        summary.put("endDate", end);
        summary.put("locationId", locationId);
        summary.put("totalRevenue", revenue);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Dashboard summary: key counts and metrics for store/warehouse managers")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        long lowStockCount = inventoryService.countLowStockItems();
        long pendingOrders = orderService.countOrdersByStatus(Order.OrderStatus.PENDING);
        List<Order> overdueOrders = orderService.getOverdueOrders();
        BigDecimal revenueLast30 = saleService.getTotalSalesRevenue(
                LocalDate.now().minusDays(30), LocalDate.now());
        BigDecimal orderValueLast30 = orderService.getTotalOrderValue(
                LocalDate.now().minusDays(30), LocalDate.now());

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("lowStockItemsCount", lowStockCount);
        dashboard.put("pendingOrdersCount", pendingOrders);
        dashboard.put("overdueOrdersCount", overdueOrders.size());
        dashboard.put("salesRevenueLast30Days", revenueLast30);
        dashboard.put("purchaseOrderValueLast30Days", orderValueLast30);
        return ResponseEntity.ok(dashboard);
    }
}
