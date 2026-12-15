
package com.apiwatch.service;

import com.apiwatch.dto.ProjectRequest;
import com.apiwatch.dto.ProjectResponse;
import com.apiwatch.entity.Project;
import com.apiwatch.entity.User;
import com.apiwatch.repository.ProjectRepository;
import com.apiwatch.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(
            ProjectRepository projectRepository,
            UserRepository userRepository) {

        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    // Create a new project
    @Transactional
    public ProjectResponse createProject(
            ProjectRequest request,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Project project = new Project();

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setUser(user);

        Project savedProject = projectRepository.save(project);

        return convertToResponse(savedProject);
    }

    // Get all projects of logged-in user
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        return projectRepository.findByUserId(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Get a specific project with ownership check
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(
            Long projectId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Project project = projectRepository
                .findByIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        return convertToResponse(project);
    }

    // Update a project with ownership check
    @Transactional
    public ProjectResponse updateProject(
            Long projectId,
            ProjectRequest request,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Project project = projectRepository
                .findByIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        project.setName(request.getName());
        project.setDescription(request.getDescription());

        Project updatedProject = projectRepository.save(project);

        return convertToResponse(updatedProject);
    }

    // Delete a project with ownership check
    @Transactional
    public void deleteProject(
            Long projectId,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        Project project = projectRepository
                .findByIdAndUserId(projectId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        projectRepository.delete(project);
    }

    // Convert Entity to DTO
    private ProjectResponse convertToResponse(Project project) {

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getCreatedAt()
        );
    }
}
