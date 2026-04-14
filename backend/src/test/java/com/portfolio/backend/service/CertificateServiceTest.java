package com.portfolio.backend.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import com.portfolio.backend.dto.CertificateRequest;
import com.portfolio.backend.dto.CertificateResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.Certificate;
import com.portfolio.backend.repository.CertificateRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {

    @Mock
    private CertificateRepository certificateRepository;

    @InjectMocks
    private CertificateService certificateService;

    @Test
    void shouldCreateCertificateWithTrimmedValues() {
        CertificateRequest request = new CertificateRequest(
            " AWS Cloud Practitioner ",
            " Amazon Web Services ",
            LocalDate.of(2025, 9, 10),
            " https://example.com/certificate/aws "
        );

        Certificate savedCertificate = Certificate.builder()
            .id("certificate-1")
            .title("AWS Cloud Practitioner")
            .issuer("Amazon Web Services")
            .issueDate(LocalDate.of(2025, 9, 10))
            .credentialUrl("https://example.com/certificate/aws")
            .build();

        when(certificateRepository.save(any(Certificate.class))).thenReturn(savedCertificate);

        CertificateResponse response = certificateService.createCertificate(request);

        assertThat(response.id()).isEqualTo("certificate-1");
        assertThat(response.title()).isEqualTo("AWS Cloud Practitioner");
        assertThat(response.issuer()).isEqualTo("Amazon Web Services");
        assertThat(response.credentialUrl()).isEqualTo("https://example.com/certificate/aws");
    }

    @Test
    void shouldReturnCertificateById() {
        Certificate certificate = Certificate.builder()
            .id("certificate-2")
            .title("Google UX Design")
            .issuer("Google")
            .issueDate(LocalDate.of(2024, 6, 1))
            .credentialUrl(null)
            .build();

        when(certificateRepository.findById("certificate-2")).thenReturn(Optional.of(certificate));

        CertificateResponse response = certificateService.getCertificateById("certificate-2");

        assertThat(response.title()).isEqualTo("Google UX Design");
        assertThat(response.issueDate()).isEqualTo(LocalDate.of(2024, 6, 1));
    }

    @Test
    void shouldThrowWhenCertificateDoesNotExist() {
        when(certificateRepository.findById("missing-id")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> certificateService.getCertificateById("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Certificate not found with id: missing-id");
    }

    @Test
    void shouldDeleteExistingCertificate() {
        when(certificateRepository.existsById("certificate-3")).thenReturn(true);

        certificateService.deleteCertificate("certificate-3");

        verify(certificateRepository).deleteById("certificate-3");
    }

    @Test
    void shouldNotDeleteMissingCertificate() {
        when(certificateRepository.existsById("missing-id")).thenReturn(false);

        assertThatThrownBy(() -> certificateService.deleteCertificate("missing-id"))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Certificate not found with id: missing-id");

        verify(certificateRepository, never()).deleteById(any());
    }
}
