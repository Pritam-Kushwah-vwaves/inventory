package com.smartretail.smart_retail_inventory.Model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity class representing a Sale transaction.
 * Maps to table SALES per inventory_schema.sql.
 */
@Entity
@Table(name = "SALES", indexes = {
        @Index(name = "idx_sale_number", columnList = "SALE_NUMBER", unique = true),
        @Index(name = "idx_sale_date", columnList = "SALE_DATE"),
        @Index(name = "idx_location", columnList = "LOCATION_ID")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"location", "salesItems"})
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "SALE_NUMBER", unique = true, length = 50)
    private String saleNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "LOCATION_ID")
    private Location location;

    @Column(name = "SALE_DATE")
    private LocalDate saleDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "SALE_CHANNEL", length = 20)
    private SaleChannel saleChannel;

    @Column(name = "TOTAL_AMOUNT", precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "TAX_AMOUNT", precision = 12, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "DISCOUNT_AMOUNT", precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "GRAND_TOTAL", precision = 12, scale = 2)
    private BigDecimal grandTotal = BigDecimal.ZERO;

    @Column(name = "PAYMENT_METHOD", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "SALE_STATUS", length = 20)
    private SaleStatus saleStatus = SaleStatus.COMPLETED;

    @Column(name = "CUSTOMER_NAME", length = 100)
    private String customerName;

    @Column(name = "CUSTOMER_EMAIL", length = 100)
    private String customerEmail;

    @Column(name = "CUSTOMER_PHONE", length = 20)
    private String customerPhone;

    @Column(name = "SALES_PERSON", length = 100)
    private String salesPerson;

    @Column(name = "NOTES", length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<SalesItem> salesItems = new HashSet<>();

    public void addSalesItem(SalesItem salesItem) {
        salesItems.add(salesItem);
        salesItem.setSale(this);
        calculateTotals();
    }

    public void removeSalesItem(SalesItem salesItem) {
        salesItems.remove(salesItem);
        salesItem.setSale(null);
        calculateTotals();
    }

    public void calculateTotals() {
        this.totalAmount = salesItems.stream()
                .map(SalesItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = taxAmount != null ? taxAmount : BigDecimal.ZERO;
        BigDecimal disc = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        this.grandTotal = this.totalAmount.add(tax).subtract(disc);
    }

    public enum SaleChannel {
        IN_STORE, ONLINE, MOBILE_APP, PHONE, WHOLESALE
    }

    public enum SaleStatus {
        PENDING, COMPLETED, CANCELLED, REFUNDED, PARTIALLY_REFUNDED
    }
}
