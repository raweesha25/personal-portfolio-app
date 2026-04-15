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
                "Data Science Undergraduate",
                "I build modern web applications.",
                "raweesha@example.com",
                "+94 71 777 6610",
                "Colombo, Sri Lanka",
                "https://github.com/raweesha25",
                "https://linkedin.com/in/raweesha-madushani"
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
                      "headline": "Data Science Undergraduate",
                      "bio": "I build modern web applications.",
                      "email": "raweesha@example.com",
                      "phoneNumber": "+94 71 777 6610",
                      "location": "Colombo, Sri Lanka",
                      "githubUrl": "https://github.com/raweesha25",
                      "linkedInUrl": "https://linkedin.com/in/raweesha-madushani"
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
                "Data Science Undergraduate",
                "I build modern web applications.",
                "raweesha@example.com",
                "+94 71 777 6610",
                "Colombo, Sri Lanka",
                "https://github.com/raweesha25",
                "https://linkedin.com/in/raweesha-madushani"
            )
        );

        mockMvc.perform(post("/api/admin/profiles")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "fullName": "Raweesha Madushani",
                      "headline": "Data Science Undergraduate",
                      "bio": "I build modern web applications.",
                      "email": "raweesha@example.com",
                      "phoneNumber": "+94 71 777 6610",
                      "location": "Colombo, Sri Lanka",
                      "githubUrl": "https://github.com/raweesha25",
                      "linkedInUrl": "https://linkedin.com/in/raweesha-madushani"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/profiles/profile-1"))
            .andExpect(jsonPath("$.headline").value("Data Science Undergraduate"))
            .andExpect(jsonPath("$.phoneNumber").value("+94 71 777 6610"))
            .andExpect(jsonPath("$.githubUrl").value("https://github.com/raweesha25"));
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
                "Data Science Undergraduate",
                "I build scalable portfolio systems.",
                "raweesha@example.com",
                "+94 71 777 6610",
                "Sri Lanka",
                "https://github.com/raweesha25",
                "https://linkedin.com/in/raweesha-madushani"
            )
        );

        mockMvc.perform(put("/api/admin/profiles/profile-1")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "fullName": "Raweesha Madushani",
                      "headline": "Data Science Undergraduate",
                      "bio": "I build scalable portfolio systems.",
                      "email": "raweesha@example.com",
                      "phoneNumber": "+94 71 777 6610",
                      "location": "Sri Lanka",
                      "githubUrl": "https://github.com/raweesha25",
                      "linkedInUrl": "https://linkedin.com/in/raweesha-madushani"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.headline").value("Data Science Undergraduate"))
            .andExpect(jsonPath("$.location").value("Sri Lanka"))
            .andExpect(jsonPath("$.linkedInUrl").value("https://linkedin.com/in/raweesha-madushani"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldDeleteProfileWhenAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/admin/profiles/profile-1"))
            .andExpect(status().isNoContent());

        verify(profileService).deleteProfile("profile-1");
    }
}
