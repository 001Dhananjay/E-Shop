package com.drinkmart.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Role entity — defines user roles (ROLE_USER, ROLE_ADMIN).
 */
@Entity
@Table(name = "roles")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "role_name", nullable = false, unique = true, length = 30)
    private String roleName;
}
