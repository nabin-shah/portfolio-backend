package com.nabin.portfolio.project;

import jakarta.persistence.*;
import lombok.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * JPA entity representing a portfolio project.
 *
 * Architecture notes:
 * - Lives in the 'project' feature package per the feature-by-layer structure
 *   defined in PROJECT_SPEC.md.
 * - Table and column names use snake_case for PostgreSQL; Java properties use camelCase.
 * - techStack is persisted as a single comma-separated String column for simplicity.
 *   A convenience method is provided to convert to/from a List<String>.
 */
@Entity
@Table(name = "projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    /**
     * Full project description stored as TEXT to accommodate longer content.
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Comma-separated list of technologies (e.g. "Java,Spring Boot,React").
     * Use {@link #getTechStackAsList()} for programmatic access as a List.
     */
    @Column(name = "tech_stack")
    private String techStack;

    @Column(name = "github_url")
    private String githubUrl;

    @Column(name = "live_url")
    private String liveUrl;

    // ---------------------------------------------------------------------------
    // Convenience helpers for techStack <-> List<String> conversion
    // ---------------------------------------------------------------------------

    /**
     * Returns the tech stack as an immutable list of individual technology names.
     */
    public List<String> getTechStackAsList() {
        if (techStack == null || techStack.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(techStack.split(","))
                .map(String::trim)
                .toList();
    }

    /**
     * Sets the tech stack from a list of technology names, stored as CSV internally.
     */
    public void setTechStackFromList(List<String> technologies) {
        this.techStack = (technologies == null || technologies.isEmpty())
                ? null
                : String.join(",", technologies);
    }
}
