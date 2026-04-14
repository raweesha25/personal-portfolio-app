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
import com.portfolio.backend.dto.ProfileResponse;
import com.portfolio.backend.service.ProfileService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProfileController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.frontend.url=http://localhost:5173")
class ProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProfileService profileService;

    @Test
    void shouldGetAllProfilesWithoutAuthentication() throws Exception {
        when(profileService.getAllProfiles()).thenReturn(List.of(
            new ProfileResponse(
                "profile-1",
                "Raweesha Madushani",
                "Full-Stack Developer",
                "I build modern web applications.",
                "raweesha@example.com",
                "Colombo, Sri Lanka"
            )
        ));

        mockMvc.perform(get("/api/profiles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("profile-1"))
            .andExpect(jsonPath("$[0].fullName").value("Raweesha Madushani"));
    }

    @Test
    void shouldRequireAuthenticationForCreateProfile() throws Exception {
        mockMvc.perform(post("/api/admin/profiles")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "fullName": "Raweesha Madushani",
                      "headline": "Full-Stack Developer",
                      "bio": "I build modern web applications.",
                      "email": "raweesha@example.com",
                      "location": "Colombo, Sri Lanka"
                    }
                    """))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldCreateProfileWhenAuthenticated() throws Exception {
        when(profileService.createProfile(org.mockito.ArgumentMatchers.any())).thenReturn(
            new ProfileResponse(
                "profile-1",
                "Raweesha Madushani",
                "Full-Stack Developer",
                "I build modern web applications.",
                "raweesha@example.com",
                "Colombo, Sri Lanka"
            )
        );

        mockMvc.perform(post("/api/admin/profiles")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "fullName": "Raweesha Madushani",
                      "headline": "Full-Stack Developer",
                      "bio": "I build modern web applications.",
                      "email": "raweesha@example.com",
                      "location": "Colombo, Sri Lanka"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/profiles/profile-1"))
            .andExpect(jsonPath("$.headline").value("Full-Stack Developer"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldUpdateProfileWhenAuthenticated() throws Exception {
        when(profileService.updateProfile(
            org.mockito.ArgumentMatchers.eq("profile-1"),
            org.mockito.ArgumentMatchers.any()
        )).thenReturn(
            new ProfileResponse(
                "profile-1",
                "Raweesha Madushani",
                "Senior Full-Stack Developer",
                "I build scalable portfolio systems.",
                "raweesha@example.com",
                "Sri Lanka"
            )
        );

        mockMvc.perform(put("/api/admin/profiles/profile-1")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "fullName": "Raweesha Madushani",
                      "headline": "Senior Full-Stack Developer",
                      "bio": "I build scalable portfolio systems.",
                      "email": "raweesha@example.com",
                      "location": "Sri Lanka"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.headline").value("Senior Full-Stack Developer"))
            .andExpect(jsonPath("$.location").value("Sri Lanka"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldDeleteProfileWhenAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/admin/profiles/profile-1"))
            .andExpect(status().isNoContent());

        verify(profileService).deleteProfile("profile-1");
    }
}
