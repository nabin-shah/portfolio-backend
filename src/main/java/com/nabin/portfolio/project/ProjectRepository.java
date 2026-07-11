package com.nabin.portfolio.project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Data access layer for {@link Project} entities.
 *
 * Extends JpaRepository which provides:
 * - Standard CRUD operations (save, findById, findAll, delete, etc.)
 * - Pagination and sorting support
 *
 * Custom query methods can be added here as the feature evolves
 * (e.g. findByTitleContaining, findByTechStackContaining).
 */
@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
}
