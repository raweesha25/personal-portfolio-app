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
import com.portfolio.backend.dto.SkillResponse;
import com.portfolio.backend.service.SkillService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SkillController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.frontend.url=http://localhost:5173")
class SkillControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SkillService skillService;

    @Test
    void shouldGetAllSkillsWithoutAuthentication() throws Exception {
        when(skillService.getAllSkills()).thenReturn(List.of(
            new SkillResponse("skill-1", "React", "Frontend", "Advanced")
        ));

        mockMvc.perform(get("/api/skills"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("skill-1"))
            .andExpect(jsonPath("$[0].name").value("React"));
    }

    @Test
    void shouldRequireAuthenticationForCreateSkill() throws Exception {
        mockMvc.perform(post("/api/admin/skills")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "name": "React",
                      "category": "Frontend",
                      "level": "Advanced"
                    }
                    """))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldCreateSkillWhenAuthenticated() throws Exception {
        when(skillService.createSkill(org.mockito.ArgumentMatchers.any())).thenReturn(
            new SkillResponse("skill-1", "React", "Frontend", "Advanced")
        );

        mockMvc.perform(post("/api/admin/skills")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "name": "React",
                      "category": "Frontend",
                      "level": "Advanced"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/skills/skill-1"))
            .andExpect(jsonPath("$.name").value("React"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldUpdateSkillWhenAuthenticated() throws Exception {
        when(skillService.updateSkill(org.mockito.ArgumentMatchers.eq("skill-1"), org.mockito.ArgumentMatchers.any()))
            .thenReturn(new SkillResponse("skill-1", "Spring Boot", "Backend", "Intermediate"));

        mockMvc.perform(put("/api/admin/skills/skill-1")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "name": "Spring Boot",
                      "category": "Backend",
                      "level": "Intermediate"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Spring Boot"))
            .andExpect(jsonPath("$.category").value("Backend"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldDeleteSkillWhenAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/admin/skills/skill-1"))
            .andExpect(status().isNoContent());

        verify(skillService).deleteSkill("skill-1");
    }
}
