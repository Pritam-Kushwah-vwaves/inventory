package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Inventory;
import com.smartretail.smart_retail_inventory.Model.Location;
import com.smartretail.smart_retail_inventory.Model.Product;
import com.smartretail.smart_retail_inventory.ExceptionHandling.ResourceNotFoundException;
import com.smartretail.smart_retail_inventory.ExceptionHandling.InsufficientStockException;
import com.smartretail.smart_retail_inventory.Repository.InventoryRepository;
import com.smartretail.smart_retail_inventory.Repository.LocationRepository;
import com.smartretail.smart_retail_inventory.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Service implementation for Inventory operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final LocationRepository locationRepository;
    private final LowStockNotificationService lowStockNotificationService;

    @Override
    public Inventory createInventory(Inventory inventory) {
        log.info("Creating inventory for product ID: {} at location ID: {}",
                inventory.getProduct().getId(), inventory.getLocation().getId());

        // Verify product and location exist
        Product product = productRepository.findById(inventory.getProduct().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Location location = locationRepository.findById(inventory.getLocation().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));

        inventory.setProduct(product);
        inventory.setLocation(location);

        Inventory saved = inventoryRepository.save(inventory);
        lowStockNotificationService.clearLowStockNotifiedIfRecovered(saved);
        lowStockNotificationService.notifyIfNewlyLowStock(saved, false);
        return saved;
    }

    @Override
    public Inventory updateInventory(Long id, Inventory inventory) {
        log.info("Updating inventory with ID: {}", id);

        Inventory existingInventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found with ID: " + id));

        boolean wasLowStock = existingInventory.isLowStock();

        existingInventory.setQuantityOnHand(inventory.getQuantityOnHand());
        existingInventory.setQuantityReserved(inventory.getQuantityReserved());
        existingInventory.setMinimumStockLevel(inventory.getMinimumStockLevel());
        existingInventory.setMaximumStockLevel(inventory.getMaximumStockLevel());
        existingInventory.setReorderPoint(inventory.getReorderPoint());
        existingInventory.setBinLocation(inventory.getBinLocation());

        Inventory saved = inventoryRepository.save(existingInventory);
        lowStockNotificationService.clearLowStockNotifiedIfRecovered(saved);
        lowStockNotificationService.notifyIfNewlyLowStock(saved, wasLowStock);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Inventory> getInventoryById(Long id) {
        log.debug("Fetching inventory with ID: {}", id);
        return inventoryRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Inventory> getInventoryByProductAndLocation(Long productId, Long locationId) {
        log.debug("Fetching inventory for product: {} at location: {}", productId, locationId);
        return inventoryRepository.findByProduct_IdAndLocation_Id(productId, locationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Inventory> getAllInventory() {
        log.debug("Fetching all inventory");
        return inventoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Inventory> getInventoryByProduct(Long productId) {
        log.debug("Fetching inventory for product: {}", productId);
        return inventoryRepository.findByProduct_Id(productId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Inventory> getInventoryByLocation(Long locationId) {
        log.debug("Fetching inventory for location: {}", locationId);
        return inventoryRepository.findByLocation_Id(locationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Inventory> getLowStockItems() {
        log.debug("Fetching low stock items");
        return inventoryRepository.findLowStockItems();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Inventory> getLowStockItemsByLocation(Long locationId) {
        log.debug("Fetching low stock items for location: {}", locationId);
        return inventoryRepository.findLowStockItemsByLocation(locationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Inventory> getOutOfStockItems() {
        log.debug("Fetching out of stock items");
        return inventoryRepository.findOutOfStockItems();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Inventory> getOverstockedItems() {
        log.debug("Fetching overstocked items");
        return inventoryRepository.findOverstockedItems();
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getTotalStockByProduct(Long productId) {
        log.debug("Calculating total stock for product: {}", productId);
        Integer total = inventoryRepository.getTotalStockByProduct(productId);
        return total != null ? total : 0;
    }

    @Override
    @Transactional(readOnly = true)
    public Long countLowStockItems() {
        log.debug("Counting low stock items");
        return inventoryRepository.countLowStockItems();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateInventoryValueByLocation(Long locationId) {
        log.debug("Calculating inventory value for location: {}", locationId);
        BigDecimal value = inventoryRepository.calculateInventoryValueByLocation(locationId);
        return value != null ? value : BigDecimal.ZERO;
    }

    @Override
    public Inventory addStock(Long productId, Long locationId, Integer quantity) {
        log.info("Adding {} units of stock for product: {} at location: {}", quantity, productId, locationId);

        Inventory inventory = inventoryRepository.findByProduct_IdAndLocation_Id(productId, locationId)
                .orElseGet(() -> {
                    Product product = productRepository.findById(productId)
                            .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
                    Location location = locationRepository.findById(locationId)
                            .orElseThrow(() -> new ResourceNotFoundException("Location not found"));

                    return Inventory.builder()
                            .product(product)
                            .location(location)
                            .quantityOnHand(0)
                            .build();
                });

        boolean wasLowStock = inventory.getId() != null && inventory.isLowStock();
        inventory.addStock(quantity);
        Inventory saved = inventoryRepository.save(inventory);
        lowStockNotificationService.clearLowStockNotifiedIfRecovered(saved);
        lowStockNotificationService.notifyIfNewlyLowStock(saved, wasLowStock);
        return saved;
    }

    @Override
    public Inventory removeStock(Long productId, Long locationId, Integer quantity) {
        log.info("Removing {} units of stock for product: {} at location: {}", quantity, productId, locationId);

        Inventory inventory = inventoryRepository.findByProduct_IdAndLocation_Id(productId, locationId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

        if (inventory.getQuantityOnHand() < quantity) {
            throw new InsufficientStockException("Insufficient stock. Available: " +
                    inventory.getQuantityOnHand() + ", Requested: " + quantity);
        }

        boolean wasLowStock = inventory.isLowStock();
        inventory.removeStock(quantity);
        Inventory saved = inventoryRepository.save(inventory);
        lowStockNotificationService.clearLowStockNotifiedIfRecovered(saved);
        lowStockNotificationService.notifyIfNewlyLowStock(saved, wasLowStock);
        return saved;
    }

    @Override
    public Inventory transferStock(Long productId, Long fromLocationId, Long toLocationId, Integer quantity) {
        log.info("Transferring {} units of product: {} from location: {} to location: {}",
                quantity, productId, fromLocationId, toLocationId);

        // Remove from source
        removeStock(productId, fromLocationId, quantity);

        // Add to destination
        return addStock(productId, toLocationId, quantity);
    }

    @Override
    public Inventory adjustStock(Long productId, Long locationId, Integer newQuantity, String reason) {
        log.info("Adjusting stock for product: {} at location: {} to {} units. Reason: {}",
                productId, locationId, newQuantity, reason);

        Inventory inventory = inventoryRepository.findByProduct_IdAndLocation_Id(productId, locationId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));

        boolean wasLowStock = inventory.isLowStock();
        inventory.updateQuantity(newQuantity);
        Inventory saved = inventoryRepository.save(inventory);
        lowStockNotificationService.clearLowStockNotifiedIfRecovered(saved);
        lowStockNotificationService.notifyIfNewlyLowStock(saved, wasLowStock);
        return saved;
    }

    @Override
    public void deleteInventory(Long id) {
        log.info("Deleting inventory with ID: {}", id);

        if (!inventoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Inventory not found with ID: " + id);
        }

        inventoryRepository.deleteById(id);
    }
}