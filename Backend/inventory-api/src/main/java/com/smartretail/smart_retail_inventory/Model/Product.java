package com.smartretail.smart_retail_inventory.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity class representing a Product.
 * Maps to table PRODUCTS per inventory_schema.sql (PK column is "id").
 */
@Entity
@Table(name = "PRODUCTS", indexes = {
        @Index(name = "idx_sku", columnList = "SKU", unique = true),
        @Index(name = "idx_category", columnList = "CATEGORY")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"inventoryItems", "orderItems", "productSuppliers"})
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "SKU", unique = true, length = 50)
    private String sku;

    @Column(name = "NAME", length = 200)
    private String name;

    @Column(name = "DESCRIPTION", length = 1000)
    private String description;

    @Column(name = "CATEGORY", length = 100)
    private String category;

    @Column(name = "PRICE", precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "COST_PRICE", precision = 10, scale = 2)
    private BigDecimal costPrice;

    @Column(name = "UNIT", length = 50)
    private String unit;

    @Column(name = "REORDER_LEVEL")
    private Integer reorderLevel = 10;

    @Column(name = "REORDER_QUANTITY")
    private Integer reorderQuantity = 50;

    @Column(name = "ACTIVE")
    private Boolean active = true;

    @Column(name = "IMAGE_URL", length = 500)
    private String imageUrl;

    @Column(name = "BARCODE", length = 100)
    private String barcode;

    @Column(name = "WEIGHT", precision = 5, scale = 2)
    private BigDecimal weight;

    @Column(name = "DIMENSIONS", length = 100)
    private String dimensions;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private Set<Inventory> inventoryItems = new HashSet<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private Set<OrderItem> orderItems = new HashSet<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private Set<ProductSupplier> productSuppliers = new HashSet<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private Set<SalesItem> salesItems = new HashSet<>();

    public void addInventoryItem(Inventory inventory) {
        inventoryItems.add(inventory);
        inventory.setProduct(this);
    }

    public void removeInventoryItem(Inventory inventory) {
        inventoryItems.remove(inventory);
        inventory.setProduct(null);
    }

    public void addProductSupplier(ProductSupplier productSupplier) {
        productSuppliers.add(productSupplier);
        productSupplier.setProduct(this);
    }

    public void removeProductSupplier(ProductSupplier productSupplier) {
        productSuppliers.remove(productSupplier);
        productSupplier.setProduct(null);
    }
}
