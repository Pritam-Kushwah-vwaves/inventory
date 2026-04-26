package com.smartretail.smart_retail_inventory.Service;

import com.smartretail.smart_retail_inventory.Model.Location;
import com.smartretail.smart_retail_inventory.Model.Product;
import com.smartretail.smart_retail_inventory.Model.Sale;
import com.smartretail.smart_retail_inventory.Model.SalesItem;
import com.smartretail.smart_retail_inventory.ExceptionHandling.DuplicateResourceException;
import com.smartretail.smart_retail_inventory.ExceptionHandling.ResourceNotFoundException;
import com.smartretail.smart_retail_inventory.Repository.LocationRepository;
import com.smartretail.smart_retail_inventory.Repository.ProductRepository;
import com.smartretail.smart_retail_inventory.Repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Service implementation for Sale operations.
 * Completed sales decrement inventory at the sale location; cancelled/refunded updates restore stock.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class SaleServiceImpl implements SaleService {

    private final SaleRepository saleRepository;
    private final LocationRepository locationRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;

    @Override
    public Sale createSale(Sale sale) {
        log.info("Creating sale: {}", sale.getSaleNumber());
        if (saleRepository.existsBySaleNumber(sale.getSaleNumber())) {
            throw new DuplicateResourceException("Sale with number " + sale.getSaleNumber() + " already exists");
        }
        Location location = locationRepository.findById(sale.getLocation().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        sale.setLocation(location);
        List<SalesItem> incomingItems = sale.getSalesItems() != null ? new ArrayList<>(sale.getSalesItems()) : List.of();
        sale.setSalesItems(new HashSet<>());
        if (sale.getTaxAmount() == null) sale.setTaxAmount(BigDecimal.ZERO);
        if (sale.getDiscountAmount() == null) sale.setDiscountAmount(BigDecimal.ZERO);
        if (sale.getSaleStatus() == null) {
            sale.setSaleStatus(Sale.SaleStatus.COMPLETED);
        }

        for (SalesItem item : incomingItems) {
            Product product = productRepository.findById(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + item.getProduct().getId()));
                item.setProduct(product);
                item.setSale(sale);
                if (item.getDiscountPercent() == null) item.setDiscountPercent(BigDecimal.ZERO);
                if (item.getDiscountAmount() == null) item.setDiscountAmount(BigDecimal.ZERO);
            item.calculateTotalPrice();
            sale.addSalesItem(item);
        }
        sale.calculateTotals();
        Sale saved = saleRepository.save(sale);
        if (deductsInventory(saved.getSaleStatus())) {
            applySaleToInventory(saved, true);
        }
        return saved;
    }

    @Override
    public Sale updateSale(Long id, Sale sale) {
        log.info("Updating sale with ID: {}", id);
        Sale existing = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with ID: " + id));

        SaleInventorySnapshot before = snapshotSaleInventory(existing);

        if (!existing.getSaleNumber().equals(sale.getSaleNumber())
                && saleRepository.existsBySaleNumber(sale.getSaleNumber())) {
            throw new DuplicateResourceException("Sale with number " + sale.getSaleNumber() + " already exists");
        }
        existing.setSaleNumber(sale.getSaleNumber());
        existing.setSaleDate(sale.getSaleDate());
        existing.setSaleChannel(sale.getSaleChannel());
        if (sale.getSaleStatus() != null) {
            existing.setSaleStatus(sale.getSaleStatus());
        }
        existing.setTaxAmount(sale.getTaxAmount() != null ? sale.getTaxAmount() : BigDecimal.ZERO);
        existing.setDiscountAmount(sale.getDiscountAmount() != null ? sale.getDiscountAmount() : BigDecimal.ZERO);
        existing.setPaymentMethod(sale.getPaymentMethod());
        existing.setCustomerName(sale.getCustomerName());
        existing.setCustomerEmail(sale.getCustomerEmail());
        existing.setCustomerPhone(sale.getCustomerPhone());
        existing.setSalesPerson(sale.getSalesPerson());
        existing.setNotes(sale.getNotes());

        if (sale.getLocation() != null && sale.getLocation().getId() != null) {
            Location location = locationRepository.findById(sale.getLocation().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
            existing.setLocation(location);
        }

        if (sale.getSalesItems() != null && !sale.getSalesItems().isEmpty()) {
            existing.getSalesItems().clear();
            for (SalesItem item : new ArrayList<>(sale.getSalesItems())) {
                Product product = productRepository.findById(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + item.getProduct().getId()));
                item.setProduct(product);
                item.setSale(existing);
                if (item.getDiscountPercent() == null) item.setDiscountPercent(BigDecimal.ZERO);
                if (item.getDiscountAmount() == null) item.setDiscountAmount(BigDecimal.ZERO);
                item.calculateTotalPrice();
                existing.addSalesItem(item);
            }
        }
        existing.calculateTotals();
        Sale saved = saleRepository.save(existing);
        reconcileInventoryAfterSaleUpdate(before, saved);
        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Sale> getSaleById(Long id) {
        return saleRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Sale> getSaleByNumber(String saleNumber) {
        return saleRepository.findBySaleNumber(saleNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sale> getAllSales() {
        return saleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sale> getSalesByLocation(Long locationId) {
        return saleRepository.findByLocation_Id(locationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sale> getSalesByStatus(Sale.SaleStatus status) {
        return saleRepository.findBySaleStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sale> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        return saleRepository.findSalesByDateRange(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sale> getSalesByLocationAndDateRange(Long locationId, LocalDate startDate, LocalDate endDate) {
        return saleRepository.findSalesByLocationAndDateRange(locationId, startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalSalesRevenue(LocalDate startDate, LocalDate endDate) {
        return saleRepository.calculateTotalSalesRevenue(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalSalesRevenueByLocation(Long locationId, LocalDate startDate, LocalDate endDate) {
        return saleRepository.calculateTotalSalesRevenueByLocation(locationId, startDate, endDate);
    }

    @Override
    public void deleteSale(Long id) {
        log.info("Deleting sale with ID: {}", id);
        Sale sale = saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with ID: " + id));
        if (deductsInventory(sale.getSaleStatus())) {
            applySaleToInventory(sale, false);
        }
        saleRepository.delete(sale);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsBySaleNumber(String saleNumber) {
        return saleRepository.existsBySaleNumber(saleNumber);
    }

    private static boolean deductsInventory(Sale.SaleStatus status) {
        return status == Sale.SaleStatus.COMPLETED || status == Sale.SaleStatus.PARTIALLY_REFUNDED;
    }

    private static Map<Long, Integer> quantitiesByProduct(Set<SalesItem> items) {
        Map<Long, Integer> map = new HashMap<>();
        if (items == null) {
            return map;
        }
        for (SalesItem si : items) {
            if (si.getProduct() == null || si.getProduct().getId() == null || si.getQuantity() == null) {
                continue;
            }
            map.merge(si.getProduct().getId(), si.getQuantity(), Integer::sum);
        }
        return map;
    }

    private void applySaleToInventory(Sale sale, boolean deduct) {
        Long locationId = sale.getLocation().getId();
        Map<Long, Integer> qty = quantitiesByProduct(sale.getSalesItems());
        for (Map.Entry<Long, Integer> e : qty.entrySet()) {
            int q = e.getValue();
            if (q <= 0) {
                continue;
            }
            if (deduct) {
                inventoryService.removeStock(e.getKey(), locationId, q);
            } else {
                inventoryService.addStock(e.getKey(), locationId, q);
            }
        }
    }

    private record SaleInventorySnapshot(Long locationId, Sale.SaleStatus status, Map<Long, Integer> qtyByProduct) {}

    private SaleInventorySnapshot snapshotSaleInventory(Sale sale) {
        Sale.SaleStatus st = sale.getSaleStatus() != null ? sale.getSaleStatus() : Sale.SaleStatus.COMPLETED;
        return new SaleInventorySnapshot(sale.getLocation().getId(), st, quantitiesByProduct(sale.getSalesItems()));
    }

    private void reconcileInventoryAfterSaleUpdate(SaleInventorySnapshot before, Sale after) {
        Sale.SaleStatus afterStatus = after.getSaleStatus() != null ? after.getSaleStatus() : Sale.SaleStatus.COMPLETED;
        Long afterLoc = after.getLocation().getId();
        Map<Long, Integer> afterQty = quantitiesByProduct(after.getSalesItems());

        boolean beforeDeducted = deductsInventory(before.status());
        boolean afterDeducted = deductsInventory(afterStatus);

        if (beforeDeducted && !afterDeducted) {
            restoreAt(before.locationId(), before.qtyByProduct());
            return;
        }
        if (!beforeDeducted && afterDeducted) {
            deductAt(afterLoc, afterQty);
            return;
        }
        if (beforeDeducted && afterDeducted) {
            if (!Objects.equals(before.locationId(), afterLoc) || !before.qtyByProduct().equals(afterQty)) {
                restoreAt(before.locationId(), before.qtyByProduct());
                deductAt(afterLoc, afterQty);
            }
        }
    }

    private void restoreAt(Long locationId, Map<Long, Integer> qtyByProduct) {
        for (Map.Entry<Long, Integer> e : qtyByProduct.entrySet()) {
            int q = e.getValue();
            if (q > 0) {
                inventoryService.addStock(e.getKey(), locationId, q);
            }
        }
    }

    private void deductAt(Long locationId, Map<Long, Integer> qtyByProduct) {
        for (Map.Entry<Long, Integer> e : qtyByProduct.entrySet()) {
            int q = e.getValue();
            if (q > 0) {
                inventoryService.removeStock(e.getKey(), locationId, q);
            }
        }
    }
}
