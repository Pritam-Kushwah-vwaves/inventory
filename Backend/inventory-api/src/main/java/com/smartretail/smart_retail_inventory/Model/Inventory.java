package com.smartretail.smart_retail_inventory.Model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entity class representing Inventory.
 * Tracks stock levels of products at different locations.
 * Maps to table INVENTORY per inventory_schema.sql.
 */
@Entity
@Table(name = "INVENTORY",
        uniqueConstraints = @UniqueConstraint(columnNames = {"PRODUCT_FK", "LOCATION_ID"}),
        indexes = {
                @Index(name = "idx_product_location", columnList = "PRODUCT_FK, LOCATION_ID"),
                @Index(name = "idx_quantity", columnList = "QUANTITY_ON_HAND")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"product", "location"})
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCT_FK")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LOCATION_ID")
    private Location location;

    @Column(name = "QUANTITY_ON_HAND")
    private Integer quantityOnHand = 0;

    @Column(name = "QUANTITY_RESERVED")
    private Integer quantityReserved = 0;

    @Column(name = "QUANTITY_AVAILABLE")
    private Integer quantityAvailable = 0;

    @Column(name = "MINIMUM_STOCK_LEVEL")
    private Integer minimumStockLevel = 10;

    @Column(name = "MAXIMUM_STOCK_LEVEL")
    private Integer maximumStockLevel = 1000;

    @Column(name = "REORDER_POINT")
    private Integer reorderPoint = 10;

    @Column(name = "LAST_RESTOCKED_AT")
    private LocalDateTime lastRestockedAt;

    /**
     * When a low-stock email was last sent (initial or reminder). Cleared when stock is no longer low.
     */
    @Column(name = "LOW_STOCK_NOTIFIED_AT")
    private LocalDateTime lastLowStockNotifiedAt;

    @Column(name = "BIN_LOCATION", length = 500)
    private String binLocation;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    public void updateQuantity(Integer quantity) {
        this.quantityOnHand = quantity;
        calculateAvailableQuantity();
    }

    public void addStock(Integer quantity) {
        this.quantityOnHand += quantity;
        this.lastRestockedAt = LocalDateTime.now();
        calculateAvailableQuantity();
    }

    public void removeStock(Integer quantity) {
        if (this.quantityOnHand >= quantity) {
            this.quantityOnHand -= quantity;
            calculateAvailableQuantity();
        } else {
            throw new IllegalArgumentException("Insufficient stock. Available: " + quantityOnHand + ", Requested: " + quantity);
        }
    }

    public void reserveStock(Integer quantity) {
        if (getQuantityAvailable() >= quantity) {
            this.quantityReserved += quantity;
            calculateAvailableQuantity();
        } else {
            throw new IllegalArgumentException("Insufficient available stock. Available: " + getQuantityAvailable() + ", Requested: " + quantity);
        }
    }

    public void releaseReservedStock(Integer quantity) {
        if (this.quantityReserved >= quantity) {
            this.quantityReserved -= quantity;
            calculateAvailableQuantity();
        }
    }

    private void calculateAvailableQuantity() {
        int stock = this.quantityOnHand==null?0:quantityOnHand;
        int reserved = this.quantityReserved==null?0:quantityReserved;
       // this.quantityAvailable = this.quantityOnHand - this.quantityReserved;
        this.quantityAvailable = stock-reserved;
    }

    public boolean isLowStock() {
        int stock = this.quantityOnHand != null ? this.quantityOnHand : 0;
        int rp = this.reorderPoint != null ? this.reorderPoint : 0;
        return stock <= rp;
    }

    public boolean needsReorder() {
        return isLowStock();
    }
}
