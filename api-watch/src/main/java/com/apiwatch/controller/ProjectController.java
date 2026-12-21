

package com.apiwatch.controller;

import com.apiwatch.dto.ProjectRequest;
import com.apiwatch.dto.ProjectResponse;
import com.apiwatch.service.ProjectService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@Tag(
        name = "Projects",
        description = "Create, view, update and delete API monitoring projects"
)
@SecurityRequirement(name = "bearerAuth")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @Operation(
            summary = "Create a project",
            description = "Creates a new monitoring project for the authenticated user."
    )
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody ProjectRequest request,
            Authentication authentication) {

        ProjectResponse response = projectService.createProject(
                request,
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    @Operation(
            summary = "Get all projects",
            description = "Retrieves all projects belonging to the authenticated user."
    )
    public ResponseEntity<List<ProjectResponse>> getAllProjects(
            Authentication authentication) {

        List<ProjectResponse> projects =
                projectService.getAllProjects(authentication.getName());

        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get project by ID",
            description = "Retrieves a specific project using its project ID."
    )
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable Long id,
            Authentication authentication) {

        System.out.println("GET PROJECT - Authenticated user: "
                + authentication.getName());

        ProjectResponse response = projectService.getProjectById(
                id,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update a project",
            description = "Updates the details of an existing project owned by the authenticated user."
    )
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectRequest request,
            Authentication authentication) {

        ProjectResponse response = projectService.updateProject(
                id,
                request,
                authentication.getName()
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a project",
            description = "Deletes a project belonging to the authenticated user."
    )
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long id,
            Authentication authentication) {

        projectService.deleteProject(
                id,
                authentication.getName()
        );

        return ResponseEntity.noContent().build();
    }
}

