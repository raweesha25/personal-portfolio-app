package com.portfolio.backend.controller;

import java.net.URI;
import java.util.List;

import com.portfolio.backend.dto.ProjectRequest;
import com.portfolio.backend.dto.ProjectResponse;
import com.portfolio.backend.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping("/api/projects")
    public List<ProjectResponse> getAllProjects() {
        return projectService.getAllProjects();
    }

    @GetMapping("/api/projects/{id}")
    public ProjectResponse getProjectById(@PathVariable String id) {
        return projectService.getProjectById(id);
    }

    @PostMapping("/api/admin/projects")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request) {
        ProjectResponse createdProject = projectService.createProject(request);
        return ResponseEntity
            .created(URI.create("/api/projects/" + createdProject.id()))
            .body(createdProject);
    }

    @PutMapping("/api/admin/projects/{id}")
    public ProjectResponse updateProject(@PathVariable String id, @Valid @RequestBody ProjectRequest request) {
        return projectService.updateProject(id, request);
    }

    @DeleteMapping("/api/admin/projects/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable String id) {
        projectService.deleteProject(id);
        return ResponseEntity.noContent().build();
    }
}
