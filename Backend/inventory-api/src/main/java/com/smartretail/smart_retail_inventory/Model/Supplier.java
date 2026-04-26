package com.smartretail.smart_retail_inventory.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity class representing a Supplier.
 * Maps to table SUPPLIERS per inventory_schema.sql.
 * Note: schema uses PIN_CODE (not ZIP_CODE).
 */
@Entity
@Table(name = "SUPPLIERS", indexes = {
        @Index(name = "idx_supplier_code", columnList = "SUPPLIER_CODE", unique = true),
        @Index(name = "idx_supplier_name", columnList = "NAME")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"orders", "productSuppliers"})
public class Supplier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "SUPPLIER_CODE", unique = true, length = 50)
    private String supplierCode;

    @Column(name = "NAME", length = 200)
    private String name;

    @Column(name = "CONTACT_PERSON", length = 200)
    private String contactPerson;

    @Column(name = "EMAIL", length = 100)
    private String email;

    @Column(name = "PHONE", length = 20)
    private String phone;

    @Column(name = "ALTERNATE_PHONE", length = 20)
    private String alternatePhone;

    @Column(name = "ADDRESS", length = 500)
    private String address;

    @Column(name = "CITY", length = 100)
    private String city;

    @Column(name = "STATE", length = 100)
    private String state;

    @Column(name = "PIN_CODE", length = 20)
    private String pinCode;

    @Column(name = "COUNTRY", length = 100)
    private String country;

    @Column(name = "TAX_ID", length = 50)
    private String taxId;

    @Column(name = "PAYMENT_TERMS", length = 50)
    private String paymentTerms;

    @Column(name = "ACTIVE")
    private Boolean active = true;

    @Column(name = "RATING")
    private Double rating;

    @Column(name = "NOTES", length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private Set<Order> orders = new HashSet<>();

    @OneToMany(mappedBy = "supplier", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private Set<ProductSupplier> productSuppliers = new HashSet<>();

    public void addOrder(Order order) {
        orders.add(order);
        order.setSupplier(this);
    }

    public void removeOrder(Order order) {
        orders.remove(order);
        order.setSupplier(null);
    }

    public void addProductSupplier(ProductSupplier productSupplier) {
        productSuppliers.add(productSupplier);
        productSupplier.setSupplier(this);
    }

    public void removeProductSupplier(ProductSupplier productSupplier) {
        productSuppliers.remove(productSupplier);
        productSupplier.setSupplier(null);
    }
}
