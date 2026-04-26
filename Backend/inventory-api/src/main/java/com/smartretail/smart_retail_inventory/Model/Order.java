package com.smartretail.smart_retail_inventory.Model;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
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
 * Entity class representing a Purchase Order.
 * Maps to table ORDERS per inventory_schema.sql.
 */
@Entity
@Table(name = "ORDERS", indexes = {
        @Index(name = "idx_order_number", columnList = "ORDER_NUMBER", unique = true),
        @Index(name = "idx_order_status", columnList = "ORDER_STATUS"),
        @Index(name = "idx_order_date", columnList = "ORDER_DATE")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"supplier", "destinationLocation", "orderItems"})
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "ORDER_NUMBER", unique = true, length = 50)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SUPPLIER_ID")
    private Supplier supplier;

    /** Where goods are received into stock (store or warehouse). Optional if using default from configuration. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "DESTINATION_LOCATION_ID")
    private Location destinationLocation;

    @Column(name = "ORDER_DATE")
    private LocalDate orderDate;

    @Column(name = "EXPECTED_DELIVERY_DATE")
    private LocalDate expectedDeliveryDate;

    @Column(name = "ACTUAL_DELIVERY_DATE")
    private LocalDate actualDeliveryDate;

    @Convert(converter = OrderStatusJpaConverter.class)
    @JsonDeserialize(using = OrderStatusJsonDeserializer.class)
    @Column(name = "ORDER_STATUS", length = 20)
    private OrderStatus orderStatus = OrderStatus.PENDING;

    @Column(name = "TOTAL_AMOUNT", precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "SHIPPING_COST", precision = 12, scale = 2)
    private BigDecimal shippingCost = BigDecimal.ZERO;

    @Column(name = "TAX_AMOUNT", precision = 12, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "DISCOUNT_AMOUNT", precision = 12, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "GRAND_TOTAL", precision = 12, scale = 2)
    private BigDecimal grandTotal = BigDecimal.ZERO;

    @Column(name = "PAYMENT_METHOD", length = 50)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "PAYMENT_STATUS", length = 20)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "INVOICE_NUMBER", length = 100)
    private String invoiceNumber;

    @Column(name = "TRACKING_NUMBER", length = 100)
    private String trackingNumber;

    @Column(name = "NOTES", length = 1000)
    private String notes;

    @Column(name = "CREATED_BY", length = 100)
    private String createdBy;

    @Column(name = "APPROVED_BY", length = 100)
    private String approvedBy;

    @Column(name = "APPROVED_AT")
    private LocalDateTime approvedAt;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<OrderItem> orderItems = new HashSet<>();

    public void addOrderItem(OrderItem orderItem) {
        orderItems.add(orderItem);
        orderItem.setOrder(this);
        calculateTotals();
    }

    public void removeOrderItem(OrderItem orderItem) {
        orderItems.remove(orderItem);
        orderItem.setOrder(null);
        calculateTotals();
    }

    public void calculateTotals() {
        BigDecimal total = orderItems.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalAmount = total;
        BigDecimal ship = shippingCost != null ? shippingCost : BigDecimal.ZERO;
        BigDecimal tax = taxAmount != null ? taxAmount : BigDecimal.ZERO;
        BigDecimal disc = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        this.grandTotal = total.add(ship).add(tax).subtract(disc);
    }

    @PrePersist
    void applyPersistDefaults() {
        if (orderStatus == null) {
            orderStatus = OrderStatus.PENDING;
        }
        if (paymentStatus == null) {
            paymentStatus = PaymentStatus.PENDING;
        }
    }

    public void markAsReceived() {
        this.orderStatus = OrderStatus.RECEIVED;
        this.actualDeliveryDate = LocalDate.now();
    }

    public enum OrderStatus {
        PENDING, APPROVED, PROCESSING, SHIPPED, DELIVERED, RECEIVED, CANCELLED, RETURNED
    }

    public enum PaymentStatus {
        PENDING, PARTIAL, PAID, OVERDUE, CANCELLED
    }
}
