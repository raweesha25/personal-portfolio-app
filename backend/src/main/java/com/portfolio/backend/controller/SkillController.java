package com.portfolio.backend.controller;

import java.net.URI;
import java.util.List;

import com.portfolio.backend.dto.SkillRequest;
import com.portfolio.backend.dto.SkillResponse;
import com.portfolio.backend.service.SkillService;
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
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @GetMapping("/api/skills")
    public List<SkillResponse> getAllSkills() {
        return skillService.getAllSkills();
    }

    @GetMapping("/api/skills/{id}")
    public SkillResponse getSkillById(@PathVariable String id) {
        return skillService.getSkillById(id);
    }

    @PostMapping("/api/admin/skills")
    public ResponseEntity<SkillResponse> createSkill(@Valid @RequestBody SkillRequest request) {
        SkillResponse createdSkill = skillService.createSkill(request);
        return ResponseEntity
            .created(URI.create("/api/skills/" + createdSkill.id()))
            .body(createdSkill);
    }

    @PutMapping("/api/admin/skills/{id}")
    public SkillResponse updateSkill(@PathVariable String id, @Valid @RequestBody SkillRequest request) {
        return skillService.updateSkill(id, request);
    }

    @DeleteMapping("/api/admin/skills/{id}")
    public ResponseEntity<Void> deleteSkill(@PathVariable String id) {
        skillService.deleteSkill(id);
        return ResponseEntity.noContent().build();
    }
}
