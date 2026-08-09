package com.nabin.portfolio.admin;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data access layer for {@link AdminUser} entities.
 *
 * Provides standard CRUD operations plus a custom finder for
 * authentication lookups by username.
 */
@Repository
public interface AdminUserRepository extends JpaRepository<AdminUser, Long> {

    /**
     * Finds an admin user by their unique username.
     * Used by {@link com.nabin.portfolio.security.AdminUserDetailsService}
     * during authentication.
     *
     * @param username the username to search for
     * @return an Optional containing the AdminUser if found
     */
    Optional<AdminUser> findByUsername(String username);
}
