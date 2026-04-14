package com.portfolio.backend.service;

import java.util.List;

import com.portfolio.backend.dto.CertificateRequest;
import com.portfolio.backend.dto.CertificateResponse;
import com.portfolio.backend.exception.ResourceNotFoundException;
import com.portfolio.backend.model.Certificate;
import com.portfolio.backend.repository.CertificateRepository;
import org.springframework.stereotype.Service;

@Service
public class CertificateService {

    private final CertificateRepository certificateRepository;

    public CertificateService(CertificateRepository certificateRepository) {
        this.certificateRepository = certificateRepository;
    }

    public List<CertificateResponse> getAllCertificates() {
        return certificateRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public CertificateResponse getCertificateById(String id) {
        return certificateRepository.findById(id)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException("Certificate not found with id: " + id));
    }

    public CertificateResponse createCertificate(CertificateRequest request) {
        Certificate certificate = Certificate.builder()
            .title(request.title().trim())
            .issuer(request.issuer().trim())
            .issueDate(request.issueDate())
            .credentialUrl(cleanOptionalValue(request.credentialUrl()))
            .build();

        return toResponse(certificateRepository.save(certificate));
    }

    public CertificateResponse updateCertificate(String id, CertificateRequest request) {
        Certificate existingCertificate = certificateRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Certificate not found with id: " + id));

        existingCertificate.setTitle(request.title().trim());
        existingCertificate.setIssuer(request.issuer().trim());
        existingCertificate.setIssueDate(request.issueDate());
        existingCertificate.setCredentialUrl(cleanOptionalValue(request.credentialUrl()));

        return toResponse(certificateRepository.save(existingCertificate));
    }

    public void deleteCertificate(String id) {
        if (!certificateRepository.existsById(id)) {
            throw new ResourceNotFoundException("Certificate not found with id: " + id);
        }

        certificateRepository.deleteById(id);
    }

    private CertificateResponse toResponse(Certificate certificate) {
        return new CertificateResponse(
            certificate.getId(),
            certificate.getTitle(),
            certificate.getIssuer(),
            certificate.getIssueDate(),
            certificate.getCredentialUrl()
        );
    }

    private String cleanOptionalValue(String value) {
        if (value == null) {
            return null;
        }

        String trimmedValue = value.trim();
        return trimmedValue.isEmpty() ? null : trimmedValue;
    }
}
