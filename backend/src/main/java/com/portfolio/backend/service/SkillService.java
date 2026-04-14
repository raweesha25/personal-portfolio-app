package com.portfolio.backend.service;

import java.util.List;

import com.portfolio.backend.dto.SkillRequest;
import com.portfolio.backend.dto.SkillResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.Skill;
import com.portfolio.backend.repository.SkillRepository;
import org.springframework.stereotype.Service;

@Service
public class SkillService {

    private final SkillRepository skillRepository;

    public SkillService(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    public List<SkillResponse> getAllSkills() {
        return skillRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public SkillResponse getSkillById(String id) {
        return skillRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + id));
    }

    public SkillResponse createSkill(SkillRequest request) {
        Skill skill = Skill.builder()
            .name(request.name().trim())
            .category(request.category().trim())
            .level(request.level().trim())
            .build();

        return toResponse(skillRepository.save(skill));
    }

    public SkillResponse updateSkill(String id, SkillRequest request) {
        Skill existingSkill = skillRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id: " + id));

        existingSkill.setName(request.name().trim());
        existingSkill.setCategory(request.category().trim());
        existingSkill.setLevel(request.level().trim());

        return toResponse(skillRepository.save(existingSkill));
    }

    public void deleteSkill(String id) {
        if (!skillRepository.existsById(id)) {
            throw new ResourceNotFoundException("Skill not found with id: " + id);
        }

        skillRepository.deleteById(id);
    }

    private SkillResponse toResponse(Skill skill) {
        return new SkillResponse(
            skill.getId(),
            skill.getName(),
            skill.getCategory(),
            skill.getLevel()
        );
    }
}
