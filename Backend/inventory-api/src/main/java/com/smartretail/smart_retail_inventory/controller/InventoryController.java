package com.smartretail.smart_retail_inventory.controller;

import com.smartretail.smart_retail_inventory.Model.Inventory;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface InventoryController {

    @PostMapping
    @Operation(summary = "Create new inventory record")
    ResponseEntity<Inventory> createInventory(@Valid @RequestBody Inventory inventory);

    @PutMapping("/{id}")
    @Operation(summary = "Update inventory record")
    ResponseEntity<Inventory> updateInventory(@PathVariable Long id,
                                              @Valid @RequestBody Inventory inventory);

    @GetMapping("/{id}")
    @Operation(summary = "Get inventory by ID")
    ResponseEntity<Inventory> getInventoryById(@PathVariable Long id);

    @GetMapping
    @Operation(summary = "Get all inventory")
    ResponseEntity<List<Inventory>> getAllInventory();

    @GetMapping("/product/{productId}")
    @Operation(summary = "Get inventory by product")
    ResponseEntity<List<Inventory>> getInventoryByProduct(@PathVariable Long productId);

    @GetMapping("/location/{locationId}")
    @Operation(summary = "Get inventory by location")
    ResponseEntity<List<Inventory>> getInventoryByLocation(@PathVariable Long locationId);

    @GetMapping("/low-stock")
    @Operation(summary = "Get low stock items")
    ResponseEntity<List<Inventory>> getLowStockItems();

    @GetMapping("/low-stock/{locationId}")
    @Operation(summary = "Get low stock items by location")
    ResponseEntity<List<Inventory>> getLowStockItemsByLocation(@PathVariable Long locationId);

    @GetMapping("/out-of-stock")
    @Operation(summary = "Get out of stock items")
    ResponseEntity<List<Inventory>> getOutOfStockItems();

    @GetMapping("/overstocked")
    @Operation(summary = "Get overstocked items")
    ResponseEntity<List<Inventory>> getOverstockedItems();

    @GetMapping("/total-stock/{productId}")
    @Operation(summary = "Get total stock for a product across all locations")
    ResponseEntity<Integer> getTotalStockByProduct(@PathVariable Long productId);

    @GetMapping("/low-stock/count")
    @Operation(summary = "Count low stock items")
    ResponseEntity<Long> countLowStockItems();

    @GetMapping("/value/{locationId}")
    @Operation(summary = "Calculate inventory value by location")
    ResponseEntity<BigDecimal> calculateInventoryValueByLocation(@PathVariable Long locationId);

    @PostMapping("/add-stock")
    @Operation(summary = "Add stock to inventory")
    ResponseEntity<Inventory> addStock(@RequestBody Map<String, Object> request);

    @PostMapping("/remove-stock")
    @Operation(summary = "Remove stock from inventory")
    ResponseEntity<Inventory> removeStock(@RequestBody Map<String, Object> request);

    @PostMapping("/transfer-stock")
    @Operation(summary = "Transfer stock between locations")
    ResponseEntity<Inventory> transferStock(@RequestBody Map<String, Object> request);

    @PostMapping("/adjust-stock")
    @Operation(summary = "Adjust stock quantity")
    ResponseEntity<Inventory> adjustStock(@RequestBody Map<String, Object> request);

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete inventory record")
    ResponseEntity<Void> deleteInventory(@PathVariable Long id);
}