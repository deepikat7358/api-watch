
package com.apiwatch.controller;

import com.apiwatch.dto.ProjectRequest;
import com.apiwatch.dto.ProjectResponse;
import com.apiwatch.exception.GlobalExceptionHandler;
import com.apiwatch.security.JwtService;
import com.apiwatch.service.ProjectService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtService jwtService;

    private static final String EMAIL = "deepika@example.com";

    private static final LocalDateTime CREATED_AT =
            LocalDateTime.of(2026, 12, 20, 10, 30);

    private TestingAuthenticationToken authentication() {
        return new TestingAuthenticationToken(EMAIL, null);
    }

    @Test
    void createProject_ShouldReturnCreatedProject() throws Exception {

        ProjectResponse response = new ProjectResponse(
                1L,
                "API Watch",
                "API monitoring platform",
                CREATED_AT
        );

        when(projectService.createProject(
                any(ProjectRequest.class),
                eq(EMAIL)
        )).thenReturn(response);

        mockMvc.perform(post("/api/projects")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "API Watch",
                                    "description": "API monitoring platform"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("API Watch"))
                .andExpect(jsonPath("$.description")
                        .value("API monitoring platform"))
                .andExpect(jsonPath("$.createdAt").exists());

        verify(projectService).createProject(
                any(ProjectRequest.class),
                eq(EMAIL)
        );
    }

    @Test
    void getAllProjects_ShouldReturnProjectList() throws Exception {

        List<ProjectResponse> projects = List.of(
                new ProjectResponse(
                        1L,
                        "API Watch",
                        "API monitoring platform",
                        CREATED_AT
                ),
                new ProjectResponse(
                        2L,
                        "Kavalan",
                        "Intelligent CCTV system",
                        CREATED_AT
                )
        );

        when(projectService.getAllProjects(EMAIL))
                .thenReturn(projects);

        mockMvc.perform(get("/api/projects")
                        .principal(authentication()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("API Watch"))
                .andExpect(jsonPath("$[1].name").value("Kavalan"));

        verify(projectService).getAllProjects(EMAIL);
    }

    @Test
    void getProjectById_ShouldReturnProject() throws Exception {

        ProjectResponse response = new ProjectResponse(
                1L,
                "API Watch",
                "API monitoring platform",
                CREATED_AT
        );

        when(projectService.getProjectById(1L, EMAIL))
                .thenReturn(response);

        mockMvc.perform(get("/api/projects/1")
                        .principal(authentication()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("API Watch"));

        verify(projectService).getProjectById(1L, EMAIL);
    }

    @Test
    void updateProject_ShouldReturnUpdatedProject() throws Exception {

        ProjectResponse response = new ProjectResponse(
                1L,
                "Updated API Watch",
                "Updated description",
                CREATED_AT
        );

        when(projectService.updateProject(
                eq(1L),
                any(ProjectRequest.class),
                eq(EMAIL)
        )).thenReturn(response);

        mockMvc.perform(put("/api/projects/1")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Updated API Watch",
                                    "description": "Updated description"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name")
                        .value("Updated API Watch"))
                .andExpect(jsonPath("$.description")
                        .value("Updated description"));

        verify(projectService).updateProject(
                eq(1L),
                any(ProjectRequest.class),
                eq(EMAIL)
        );
    }

    @Test
    void deleteProject_ShouldReturnNoContent() throws Exception {

        doNothing().when(projectService).deleteProject(1L, EMAIL);

        mockMvc.perform(delete("/api/projects/1")
                        .principal(authentication()))
                .andExpect(status().isNoContent());

        verify(projectService).deleteProject(1L, EMAIL);
    }

    @Test
    void createProject_WithBlankName_ShouldReturnBadRequest()
            throws Exception {

        mockMvc.perform(post("/api/projects")
                        .principal(authentication())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": " ",
                                    "description": "Test description"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(projectService);
    }
}
