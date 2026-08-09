package com.nabin.portfolio.admin;

import jakarta.persistence.*;
import lombok.*;

/**
 * JPA entity representing an administrator account for the portfolio backend.
 *
 * Architecture notes:
 * - Lives in the 'admin' feature package per the feature-by-layer structure.
 * - Passwords are stored as BCrypt hashes — never in plaintext.
 * - The role field uses a simple String (e.g. "ROLE_ADMIN") rather than an
 *   enum, keeping the design flexible for future role additions without
 *   requiring schema migrations.
 * - Table and column names use snake_case per PROJECT_SPEC.md.
 */
@Entity
@Table(name = "admin_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    /**
     * BCrypt-hashed password. Never stored or logged in plaintext.
     */
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * Spring Security role string (e.g. "ROLE_ADMIN").
     * Defaults to ROLE_ADMIN for seeded accounts.
     */
    @Column(name = "role", nullable = false)
    @Builder.Default
    private String role = "ROLE_ADMIN";
}
