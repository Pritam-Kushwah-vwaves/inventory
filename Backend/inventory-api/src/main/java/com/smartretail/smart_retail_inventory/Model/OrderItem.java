package com.smartretail.smart_retail_inventory.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity class representing an item in a purchase order.
 * Maps to table ORDER_ITEMS per inventory_schema.sql.
 */
@Entity
@Table(name = "ORDER_ITEMS", indexes = {
        @Index(name = "idx_order_item", columnList = "ORDER_ID, PRODUCT_FK")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"order", "product"})
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ORDER_ID")
    @JsonIgnore
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCT_FK")
    private Product product;

    @Column(name = "QUANTITY_ORDERED")
    private Integer quantityOrdered;

    @Column(name = "QUANTITY_RECEIVED")
    private Integer quantityReceived = 0;

    @Column(name = "UNIT_PRICE", precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "DISCOUNT_PERCENT", precision = 5, scale = 2)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(name = "DISCOUNT_AMOUNT", precision = 10, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "TOTAL_PRICE", precision = 12, scale = 2)
    private BigDecimal totalPrice;

    @Column(name = "NOTES", length = 500)
    private String notes;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    public void calculateTotalPrice() {
        BigDecimal subtotal = this.unitPrice.multiply(BigDecimal.valueOf(this.quantityOrdered));
        if (this.discountPercent != null && this.discountPercent.compareTo(BigDecimal.ZERO) > 0) {
            this.discountAmount = subtotal.multiply(this.discountPercent).divide(BigDecimal.valueOf(100));
        }
        this.totalPrice = subtotal.subtract(this.discountAmount != null ? this.discountAmount : BigDecimal.ZERO);
    }

    public boolean isFullyReceived() {
        return this.quantityReceived >= this.quantityOrdered;
    }

    public Integer getRemainingQuantity() {
        return this.quantityOrdered - this.quantityReceived;
    }

    public void receiveQuantity(Integer quantity) {
        if (quantity > getRemainingQuantity()) {
            throw new IllegalArgumentException("Received quantity cannot exceed ordered quantity");
        }
        this.quantityReceived += quantity;
    }
}
