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
 * Entity class representing a Location (Store or Warehouse).
 * Maps to table LOCATIONS per inventory_schema.sql.
 * Note: schema uses PIN_CODE (not ZIP_CODE).
 */
@Entity
@Table(name = "LOCATIONS", indexes = {
        @Index(name = "idx_location_code", columnList = "LOCATION_CODE", unique = true),
        @Index(name = "idx_location_type", columnList = "LOCATION_TYPE")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "inventoryItems")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "LOCATION_CODE", unique = true, length = 50)
    private String locationCode;

    @Column(name = "NAME", length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "LOCATION_TYPE", length = 20)
    private LocationType locationType;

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

    @Column(name = "MANAGER_NAME", length = 100)
    private String managerName;

    @Column(name = "MANAGER_EMAIL", length = 100)
    private String managerEmail;

    @Column(name = "MANAGER_PHONE", length = 20)
    private String managerPhone;

    @Column(name = "ACTIVE")
    private Boolean active = true;

    @Column(name = "CAPACITY")
    private Double capacity;

    @Column(name = "NOTES", length = 1000)
    private String notes;

    @CreationTimestamp
    @Column(name = "CREATED_AT", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "UPDATED_AT")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "location", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private Set<Inventory> inventoryItems = new HashSet<>();

    @OneToMany(mappedBy = "location", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @JsonIgnore
    private Set<Sale> sales = new HashSet<>();

    public void addInventoryItem(Inventory inventory) {
        inventoryItems.add(inventory);
        inventory.setLocation(this);
    }

    public void removeInventoryItem(Inventory inventory) {
        inventoryItems.remove(inventory);
        inventory.setLocation(null);
    }

    public enum LocationType {
        STORE,
        WAREHOUSE,
        DISTRIBUTION_CENTER
    }
}
