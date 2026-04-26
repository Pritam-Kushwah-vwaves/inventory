package com.smartretail.smart_retail_inventory.Model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity class representing the relationship between Products and Suppliers.
 * Maps to table PRODUCT_SUPPLIERS per inventory_schema.sql.
 */
@Entity
@Table(name = "PRODUCT_SUPPLIERS",
        uniqueConstraints = @UniqueConstraint(columnNames = {"PRODUCT_FK", "SUPPLIER_FK"}),
        indexes = {
                @Index(name = "idx_product_supplier", columnList = "PRODUCT_FK, SUPPLIER_FK"),
                @Index(name = "idx_preferred", columnList = "PREFERRED")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"product", "supplier"})
public class ProductSupplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCT_FK")
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SUPPLIER_FK")
    private Supplier supplier;

    @Column(name = "SUPPLIER_PRODUCT_CODE", length = 50)
    private String supplierProductCode;

    @Column(name = "SUPPLIER_PRICE", precision = 10, scale = 2)
    private BigDecimal supplierPrice;

    @Column(name = "MINIMUM_ORDER_QUANTITY")
    private Integer minimumOrderQuantity = 1;

    @Column(name = "LEAD_TIME_DAYS")
    private Integer leadTimeDays = 7;

    @Column(name = "PREFERRED")
    private Boolean preferred = false;

    @Column(name = "ACTIVE")
    private Boolean active = true;

    @Column(name = "NOTES", length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;
}
