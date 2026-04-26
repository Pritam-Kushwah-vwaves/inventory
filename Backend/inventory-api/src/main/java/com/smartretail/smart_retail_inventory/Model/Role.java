package com.smartretail.smart_retail_inventory.Model;

import jakarta.persistence.*;
import lombok.*;

/**
 * Role entity representing application roles such as ADMIN and USER.
 */
@Entity
@Table(name = "ROLES", uniqueConstraints = {
        @UniqueConstraint(name = "UK_ROLES_NAME", columnNames = "NAME")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "NAME", nullable = false, length = 50)
    private String name; // e.g. "ADMIN", "USER"

    @Column(name = "DESCRIPTION", length = 255)
    private String description;
}

