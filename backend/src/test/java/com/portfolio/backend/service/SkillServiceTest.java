package com.portfolio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.portfolio.backend.dto.SkillRequest;
import com.portfolio.backend.dto.SkillResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.Skill;
import com.portfolio.backend.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SkillServiceTest {

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private SkillService skillService;

    @Test
    void shouldCreateSkillWithTrimmedValues() {
        SkillRequest request = new SkillRequest(" React ", " Frontend ", " Advanced ");

        Skill savedSkill = Skill.builder()
            .id("skill-1")
            .name("React")
            .category("Frontend")
            .level("Advanced")
            .build();

        when(skillRepository.save(any(Skill.class))).thenReturn(savedSkill);

        SkillResponse response = skillService.createSkill(request);

        assertThat(response.id()).isEqualTo("skill-1");
        assertThat(response.name()).isEqualTo("React");
        assertThat(response.category()).isEqualTo("Frontend");
        assertThat(response.level()).isEqualTo("Advanced");
    }

    @Test
    void shouldReturnSkillById() {
        Skill skill = Skill.builder()
            .id("skill-2")
            .name("Spring Boot")
            .category("Backend")
            .level("Intermediate")
            .build();

        when(skillRepository.findById("skill-2")).thenReturn(Optional.of(skill));

        SkillResponse response = skillService.getSkillById("skill-2");

        assertThat(response.name()).isEqualTo("Spring Boot");
        assertThat(response.category()).isEqualTo("Backend");
    }

    @Test
    void shouldThrowWhenSkillDoesNotExist() {
        when(skillRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> skillService.getSkillById("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Skill not found with id: missing-id");
    }

    @Test
    void shouldDeleteExistingSkill() {
        when(skillRepository.existsById("skill-3")).thenReturn(true);

        skillService.deleteSkill("skill-3");

        verify(skillRepository).deleteById("skill-3");
    }

    @Test
    void shouldNotDeleteMissingSkill() {
        when(skillRepository.existsById("missing-id")).thenReturn(false);

        assertThatThrownBy(() -> skillService.deleteSkill("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Skill not found with id: missing-id");

        verify(skillRepository, never()).deleteById(any());
    }
}
