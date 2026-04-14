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

import java.time.LocalDate;
import java.util.List;

import com.portfolio.backend.config.SecurityConfig;
import com.portfolio.backend.dto.CertificateResponse;
import com.portfolio.backend.service.CertificateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CertificateController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "app.frontend.url=http://localhost:5173")
class CertificateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CertificateService certificateService;

    @Test
    void shouldGetAllCertificatesWithoutAuthentication() throws Exception {
        when(certificateService.getAllCertificates()).thenReturn(List.of(
            new CertificateResponse(
                "certificate-1",
                "AWS Cloud Practitioner",
                "Amazon Web Services",
                LocalDate.of(2025, 9, 10),
                "https://example.com/certificate/aws"
            )
        ));

        mockMvc.perform(get("/api/certificates"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("certificate-1"))
            .andExpect(jsonPath("$[0].title").value("AWS Cloud Practitioner"));
    }

    @Test
    void shouldRequireAuthenticationForCreateCertificate() throws Exception {
        mockMvc.perform(post("/api/admin/certificates")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "title": "AWS Cloud Practitioner",
                      "issuer": "Amazon Web Services",
                      "issueDate": "2025-09-10",
                      "credentialUrl": "https://example.com/certificate/aws"
                    }
                    """))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldCreateCertificateWhenAuthenticated() throws Exception {
        when(certificateService.createCertificate(org.mockito.ArgumentMatchers.any())).thenReturn(
            new CertificateResponse(
                "certificate-1",
                "AWS Cloud Practitioner",
                "Amazon Web Services",
                LocalDate.of(2025, 9, 10),
                "https://example.com/certificate/aws"
            )
        );

        mockMvc.perform(post("/api/admin/certificates")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "title": "AWS Cloud Practitioner",
                      "issuer": "Amazon Web Services",
                      "issueDate": "2025-09-10",
                      "credentialUrl": "https://example.com/certificate/aws"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/certificates/certificate-1"))
            .andExpect(jsonPath("$.issuer").value("Amazon Web Services"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldUpdateCertificateWhenAuthenticated() throws Exception {
        when(certificateService.updateCertificate(
            org.mockito.ArgumentMatchers.eq("certificate-1"),
            org.mockito.ArgumentMatchers.any()
        )).thenReturn(
            new CertificateResponse(
                "certificate-1",
                "Meta Front-End Developer",
                "Meta",
                LocalDate.of(2026, 1, 20),
                "https://example.com/certificate/meta"
            )
        );

        mockMvc.perform(put("/api/admin/certificates/certificate-1")
                .contentType(APPLICATION_JSON)
                .content("""
                    {
                      "title": "Meta Front-End Developer",
                      "issuer": "Meta",
                      "issueDate": "2026-01-20",
                      "credentialUrl": "https://example.com/certificate/meta"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Meta Front-End Developer"))
            .andExpect(jsonPath("$.issuer").value("Meta"));
    }

    @Test
    @WithMockUser(username = "admin@example.com")
    void shouldDeleteCertificateWhenAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/admin/certificates/certificate-1"))
            .andExpect(status().isNoContent());

        verify(certificateService).deleteCertificate("certificate-1");
    }
}
