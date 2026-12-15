
package com.apiwatch.controller;

import com.apiwatch.dto.ProjectRequest;
import com.apiwatch.dto.ProjectResponse;
import com.apiwatch.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // Create a new project
    @PostMapping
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

    // Get all projects of logged-in user
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects(
            Authentication authentication) {

        List<ProjectResponse> projects =
                projectService.getAllProjects(authentication.getName());

        return ResponseEntity.ok(projects);
    }

    // Get a specific project
    @GetMapping("/{id}")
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

    // Update an existing project
    @PutMapping("/{id}")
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

    // Delete an existing project
    @DeleteMapping("/{id}")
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

