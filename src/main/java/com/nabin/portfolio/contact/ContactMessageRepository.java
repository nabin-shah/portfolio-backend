package com.nabin.portfolio.contact;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Data access layer for {@link ContactMessage} entities.
 *
 * Extends JpaRepository which provides:
 * - Standard CRUD operations (save, findById, findAll, delete, etc.)
 * - Pagination and sorting support
 *
 * Custom query methods can be added here as the feature evolves
 * (e.g. findBySenderEmail, findByCreatedAtAfter).
 */
@Repository
public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {
}
