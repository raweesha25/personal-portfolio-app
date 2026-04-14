package com.portfolio.backend.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import com.portfolio.backend.config.SecurityConfig;
import com.portfolio.backend.dto.ContactMessageResponse;
import com.portfolio.backend.service.ContactMessageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ContactMessageController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.frontend.url=http://localhost:5173")
class ContactMessageControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ContactMessageService contactMessageService;

    @Test
    void shouldSubmitMessageWithoutAuthentication() throws Exception {
        when(contactMessageService.submitMessage(org.mockito.ArgumentMatchers.any())).thenReturn(
            new ContactMessageResponse(
                "message-1",
                "Raweesha",
                "raweesha@example.com",
                "I would like to discuss a project.",
                Instant.parse("2026-04-14T05:00:00Z"),
                false
            )
        );

        mockMvc.perform(post("/api/contact-messages")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "name": "Raweesha",
                      "email": "raweesha@example.com",
                      "message": "I would like to discuss a project."
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/admin/contact-messages/message-1"))
            .andExpect(jsonPath("$.read").value(false));
    }

    @Test
    void shouldRequireAuthenticationForAdminMessageList() throws Exception {
        mockMvc.perform(get("/api/admin/contact-messages"))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldGetAllMessagesWhenAuthenticated() throws Exception {
        when(contactMessageService.getAllMessages()).thenReturn(List.of(
            new ContactMessageResponse(
                "message-1",
                "Raweesha",
                "raweesha@example.com",
                "I would like to discuss a project.",
                Instant.parse("2026-04-14T05:00:00Z"),
                false
            )
        ));

        mockMvc.perform(get("/api/admin/contact-messages"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("message-1"))
            .andExpect(jsonPath("$[0].name").value("Raweesha"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldUpdateReadStatusWhenAuthenticated() throws Exception {
        when(contactMessageService.updateReadStatus("message-1", true)).thenReturn(
            new ContactMessageResponse(
                "message-1",
                "Raweesha",
                "raweesha@example.com",
                "I would like to discuss a project.",
                Instant.parse("2026-04-14T05:00:00Z"),
                true
            )
        );

        mockMvc.perform(patch("/api/admin/contact-messages/message-1/read")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "read": true
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.read").value(true));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldDeleteMessageWhenAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/admin/contact-messages/message-1"))
            .andExpect(status().isNoContent());

        verify(contactMessageService).deleteMessage("message-1");
    }
}
