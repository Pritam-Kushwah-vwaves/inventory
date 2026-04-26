package com.smartretail.smart_retail_inventory.Service;


import com.smartretail.smart_retail_inventory.Model.Inventory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service interface for Inventory operations.
 */
public interface InventoryService {

    Inventory createInventory(Inventory inventory);

    Inventory updateInventory(Long id, Inventory inventory);

    Optional<Inventory> getInventoryById(Long id);

    Optional<Inventory> getInventoryByProductAndLocation(Long productId, Long locationId);

    List<Inventory> getAllInventory();

    List<Inventory> getInventoryByProduct(Long productId);

    List<Inventory> getInventoryByLocation(Long locationId);

    List<Inventory> getLowStockItems();

    List<Inventory> getLowStockItemsByLocation(Long locationId);

    List<Inventory> getOutOfStockItems();

    List<Inventory> getOverstockedItems();

    Integer getTotalStockByProduct(Long productId);

    Long countLowStockItems();

    BigDecimal calculateInventoryValueByLocation(Long locationId);

    // Stock Operations
    Inventory addStock(Long productId, Long locationId, Integer quantity);

    Inventory removeStock(Long productId, Long locationId, Integer quantity);

    Inventory transferStock(Long productId, Long fromLocationId, Long toLocationId, Integer quantity);

    Inventory adjustStock(Long productId, Long locationId, Integer newQuantity, String reason);

    void deleteInventory(Long id);
}