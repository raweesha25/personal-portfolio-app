package com.portfolio.backend.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import com.portfolio.backend.config.SecurityConfig;
import com.portfolio.backend.dto.ProjectResponse;
import com.portfolio.backend.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProjectController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.frontend.url=http://localhost:5173")
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProjectService projectService;

    @Test
    void shouldGetAllProjectsWithoutAuthentication() throws Exception {
        when(projectService.getAllProjects()).thenReturn(List.of(
            new ProjectResponse(
                "project-1",
                "Portfolio App",
                "Full-stack system",
                List.of("React", "Spring Boot"),
                "https://github.com/example/portfolio",
                null,
                true
            )
        ));

        mockMvc.perform(get("/api/projects"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("project-1"))
            .andExpect(jsonPath("$[0].title").value("Portfolio App"));
    }

    @Test
    void shouldRequireAuthenticationForCreateProject() throws Exception {
        mockMvc.perform(post("/api/admin/projects")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "title": "Portfolio App",
                      "description": "Full-stack system",
                      "technologies": ["React", "Spring Boot"],
                      "githubUrl": "https://github.com/example/portfolio",
                      "liveDemoUrl": "",
                      "featured": true
                    }
                    """))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldCreateProjectWhenAuthenticated() throws Exception {
        when(projectService.createProject(org.mockito.ArgumentMatchers.any())).thenReturn(
            new ProjectResponse(
                "project-1",
                "Portfolio App",
                "Full-stack system",
                List.of("React", "Spring Boot"),
                "https://github.com/example/portfolio",
                null,
                true
            )
        );

        mockMvc.perform(post("/api/admin/projects")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "title": "Portfolio App",
                      "description": "Full-stack system",
                      "technologies": ["React", "Spring Boot"],
                      "githubUrl": "https://github.com/example/portfolio",
                      "liveDemoUrl": "",
                      "featured": true
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/projects/project-1"))
            .andExpect(jsonPath("$.title").value("Portfolio App"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldUpdateProjectWhenAuthenticated() throws Exception {
        when(projectService.updateProject(org.mockito.ArgumentMatchers.eq("project-1"), org.mockito.ArgumentMatchers.any()))
            .thenReturn(new ProjectResponse(
                "project-1",
                "Updated Portfolio App",
                "Updated description",
                List.of("React", "Spring Boot", "MongoDB"),
                "https://github.com/example/portfolio",
                "https://portfolio.example.com",
                true
            ));

        mockMvc.perform(put("/api/admin/projects/project-1")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "title": "Updated Portfolio App",
                      "description": "Updated description",
                      "technologies": ["React", "Spring Boot", "MongoDB"],
                      "githubUrl": "https://github.com/example/portfolio",
                      "liveDemoUrl": "https://portfolio.example.com",
                      "featured": true
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Updated Portfolio App"))
            .andExpect(jsonPath("$.liveDemoUrl").value("https://portfolio.example.com"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldDeleteProjectWhenAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/admin/projects/project-1"))
            .andExpect(status().isNoContent());

        verify(projectService).deleteProject("project-1");
    }
}
