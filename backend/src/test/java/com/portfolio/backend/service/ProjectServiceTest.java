package com.portfolio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import com.portfolio.backend.dto.ProjectRequest;
import com.portfolio.backend.dto.ProjectResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.Project;
import com.portfolio.backend.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void shouldCreateProjectWithCleanedValues() {
        ProjectRequest request = new ProjectRequest(
            " Portfolio App ",
            " Full-stack portfolio platform ",
            List.of(" React ", " Spring Boot ", "MongoDB"),
            " https://github.com/example/portfolio ",
            " ",
            true
        );

        Project savedProject = Project.builder()
            .id("project-1")
            .title("Portfolio App")
            .description("Full-stack portfolio platform")
            .technologies(List.of("React", "Spring Boot", "MongoDB"))
            .githubUrl("https://github.com/example/portfolio")
            .liveDemoUrl(null)
            .featured(true)
            .build();

        when(projectRepository.save(any(Project.class))).thenReturn(savedProject);

        ProjectResponse response = projectService.createProject(request);

        assertThat(response.id()).isEqualTo("project-1");
        assertThat(response.title()).isEqualTo("Portfolio App");
        assertThat(response.technologies()).containsExactly("React", "Spring Boot", "MongoDB");
        assertThat(response.liveDemoUrl()).isNull();
    }

    @Test
    void shouldReturnProjectById() {
        Project project = Project.builder()
            .id("project-2")
            .title("Campus Platform")
            .description("Team project")
            .technologies(List.of("Java", "MongoDB"))
            .githubUrl("https://github.com/example/campus")
            .liveDemoUrl(null)
            .featured(false)
            .build();

        when(projectRepository.findById("project-2")).thenReturn(Optional.of(project));

        ProjectResponse response = projectService.getProjectById("project-2");

        assertThat(response.title()).isEqualTo("Campus Platform");
        assertThat(response.featured()).isFalse();
    }

    @Test
    void shouldThrowWhenProjectDoesNotExist() {
        when(projectRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getProjectById("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Project not found with id: missing-id");
    }

    @Test
    void shouldDeleteExistingProject() {
        when(projectRepository.existsById("project-3")).thenReturn(true);

        projectService.deleteProject("project-3");

        verify(projectRepository).deleteById("project-3");
    }

    @Test
    void shouldNotDeleteMissingProject() {
        when(projectRepository.existsById("missing-id")).thenReturn(false);

        assertThatThrownBy(() -> projectService.deleteProject("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Project not found with id: missing-id");

        verify(projectRepository, never()).deleteById(any());
    }
}
