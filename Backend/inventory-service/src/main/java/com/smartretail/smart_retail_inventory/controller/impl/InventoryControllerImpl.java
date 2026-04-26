package com.smartretail.smart_retail_inventory.controller.impl;

import com.smartretail.smart_retail_inventory.Model.Inventory;
import com.smartretail.smart_retail_inventory.controller.InventoryController;
import com.smartretail.smart_retail_inventory.Service.InventoryService;
import static com.smartretail.smart_retail_inventory.Utils.Constaints.PRODUCT_ID;
import static com.smartretail.smart_retail_inventory.Utils.Constaints.LOCATION_ID;
import static com.smartretail.smart_retail_inventory.Utils.Constaints.QUANTITY;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Inventory management.
 */
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Inventory Management", description = "APIs for managing inventory")
@CrossOrigin(origins = "*")
public class InventoryControllerImpl implements InventoryController {

    private final InventoryService inventoryService;

    @Override
    public ResponseEntity<Inventory> createInventory(Inventory inventory) {
        log.info("REST request to create inventory");
        Inventory createdInventory = inventoryService.createInventory(inventory);
        return new ResponseEntity<>(createdInventory, HttpStatus.CREATED);
    }

    @Override
    public ResponseEntity<Inventory> updateInventory(Long id, Inventory inventory) {
        log.info("REST request to update inventory with ID: {}", id);
        Inventory updatedInventory = inventoryService.updateInventory(id, inventory);
        return ResponseEntity.ok(updatedInventory);
    }

    @Override
    public ResponseEntity<Inventory> getInventoryById(Long id) {
        log.info("REST request to get inventory by ID: {}", id);
        return inventoryService.getInventoryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<List<Inventory>> getAllInventory() {
        log.info("REST request to get all inventory");
        List<Inventory> inventory = inventoryService.getAllInventory();
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<List<Inventory>> getInventoryByProduct(Long productId) {
        log.info("REST request to get inventory for product: {}", productId);
        List<Inventory> inventory = inventoryService.getInventoryByProduct(productId);
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<List<Inventory>> getInventoryByLocation(Long locationId) {
        log.info("REST request to get inventory for location: {}", locationId);
        List<Inventory> inventory = inventoryService.getInventoryByLocation(locationId);
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<List<Inventory>> getLowStockItems() {
        log.info("REST request to get low stock items");
        List<Inventory> inventory = inventoryService.getLowStockItems();
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<List<Inventory>> getLowStockItemsByLocation(Long locationId) {
        log.info("REST request to get low stock items for location: {}", locationId);
        List<Inventory> inventory = inventoryService.getLowStockItemsByLocation(locationId);
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<List<Inventory>> getOutOfStockItems() {
        log.info("REST request to get out of stock items");
        List<Inventory> inventory = inventoryService.getOutOfStockItems();
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<List<Inventory>> getOverstockedItems() {
        log.info("REST request to get overstocked items");
        List<Inventory> inventory = inventoryService.getOverstockedItems();
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<Integer> getTotalStockByProduct(Long productId) {
        log.info("REST request to get total stock for product: {}", productId);
        Integer totalStock = inventoryService.getTotalStockByProduct(productId);
        return ResponseEntity.ok(totalStock);
    }

    @Override
    public ResponseEntity<Long> countLowStockItems() {
        log.info("REST request to count low stock items");
        Long count = inventoryService.countLowStockItems();
        return ResponseEntity.ok(count);
    }

    @Override
    public ResponseEntity<BigDecimal> calculateInventoryValueByLocation(Long locationId) {
        log.info("REST request to calculate inventory value for location: {}", locationId);
        BigDecimal value = inventoryService.calculateInventoryValueByLocation(locationId);
        return ResponseEntity.ok(value);
    }

    @Override
    public ResponseEntity<Inventory> addStock(Map<String, Object> request) {
        log.info("REST request to add stock");
        Long productId = Long.valueOf(request.get(PRODUCT_ID).toString());
        Long locationId = Long.valueOf(request.get(LOCATION_ID).toString());
        Integer quantity = Integer.valueOf(request.get(QUANTITY).toString());

        Inventory inventory = inventoryService.addStock(productId, locationId, quantity);
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<Inventory> removeStock(Map<String, Object> request) {
        log.info("REST request to remove stock");
        Long productId = Long.valueOf(request.get(PRODUCT_ID).toString());
        Long locationId = Long.valueOf(request.get(LOCATION_ID).toString());
        Integer quantity = Integer.valueOf(request.get(QUANTITY).toString());

        Inventory inventory = inventoryService.removeStock(productId, locationId, quantity);
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<Inventory> transferStock(Map<String, Object> request) {
        log.info("REST request to transfer stock");
        Long productId = Long.valueOf(request.get(PRODUCT_ID).toString());
        Long fromLocationId = Long.valueOf(request.get("fromLocationId").toString());
        Long toLocationId = Long.valueOf(request.get("toLocationId").toString());
        Integer quantity = Integer.valueOf(request.get("quantity").toString());

        Inventory inventory = inventoryService.transferStock(productId, fromLocationId, toLocationId, quantity);
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<Inventory> adjustStock(Map<String, Object> request) {
        log.info("REST request to adjust stock");
        Long productId = Long.valueOf(request.get(PRODUCT_ID).toString());
        Long locationId = Long.valueOf(request.get(LOCATION_ID).toString());
        Integer newQuantity = Integer.valueOf(request.get("newQuantity").toString());
        String reason = request.get("reason").toString();

        Inventory inventory = inventoryService.adjustStock(productId, locationId, newQuantity, reason);
        return ResponseEntity.ok(inventory);
    }

    @Override
    public ResponseEntity<Void> deleteInventory(Long id) {
        log.info("REST request to delete inventory with ID: {}", id);
        inventoryService.deleteInventory(id);
        return ResponseEntity.noContent().build();
    }
}
