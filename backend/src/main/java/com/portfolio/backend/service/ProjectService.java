package com.portfolio.backend.service;

import java.util.List;

import com.portfolio.backend.dto.ProjectRequest;
import com.portfolio.backend.dto.ProjectResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.Project;
import com.portfolio.backend.repository.ProjectRepository;
import org.springframework.stereotype.Service;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public ProjectResponse getProjectById(String id) {
        return projectRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));
    }

    public ProjectResponse createProject(ProjectRequest request) {
        Project project = Project.builder()
            .title(request.title().trim())
            .description(request.description().trim())
            .technologies(cleanTechnologies(request.technologies()))
            .githubUrl(cleanOptionalValue(request.githubUrl()))
            .liveDemoUrl(cleanOptionalValue(request.liveDemoUrl()))
            .featured(request.featured())
            .build();

        return toResponse(projectRepository.save(project));
    }

    public ProjectResponse updateProject(String id, ProjectRequest request) {
        Project existingProject = projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + id));

        existingProject.setTitle(request.title().trim());
        existingProject.setDescription(request.description().trim());
        existingProject.setTechnologies(cleanTechnologies(request.technologies()));
        existingProject.setGithubUrl(cleanOptionalValue(request.githubUrl()));
        existingProject.setLiveDemoUrl(cleanOptionalValue(request.liveDemoUrl()));
        existingProject.setFeatured(request.featured());

        return toResponse(projectRepository.save(existingProject));
    }

    public void deleteProject(String id) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project not found with id: " + id);
        }

        projectRepository.deleteById(id);
    }

    private ProjectResponse toResponse(Project project) {
        return new ProjectResponse(
            project.getId(),
            project.getTitle(),
            project.getDescription(),
            project.getTechnologies(),
            project.getGithubUrl(),
            project.getLiveDemoUrl(),
            project.isFeatured()
        );
    }

    private List<String> cleanTechnologies(List<String> technologies) {
        return technologies.stream()
            .map(String::trim)
            .filter(technology -> !technology.isBlank())
            .toList();
    }

    private String cleanOptionalValue(String value) {
        if (value == null) {
            return null;
        }

        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }
}
