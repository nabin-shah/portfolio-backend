package com.nabin.portfolio.project;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller exposing project-related endpoints.
 *
 * Architecture notes:
 * - Mapped to /api/projects to keep a clean, versioned API namespace.
 * - Delegates all business logic to {@link ProjectService} to keep
 *   the controller thin (per PROJECT_SPEC.md separation of concerns).
 * - Returns ResponseEntity for explicit HTTP status control.
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    /**
     * GET /api/projects
     *
     * Returns all portfolio projects as a JSON array.
     * An empty list is returned (not 404) when no projects exist yet.
     *
     * @return HTTP 200 with a list of {@link Project} entities
     */
    @GetMapping
    public ResponseEntity<List<Project>> getAllProjects() {
        List<Project> projects = projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }
}
