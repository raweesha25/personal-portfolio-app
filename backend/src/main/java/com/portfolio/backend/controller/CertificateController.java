package com.portfolio.backend.controller;

import java.net.URI;
import java.util.List;

import com.portfolio.backend.dto.CertificateRequest;
import com.portfolio.backend.dto.CertificateResponse;
import com.portfolio.backend.service.CertificateService;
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
public class CertificateController {

    private final CertificateService certificateService;

    public CertificateController(CertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/api/certificates")
    public List<CertificateResponse> getAllCertificates() {
        return certificateService.getAllCertificates();
    }

    @GetMapping("/api/certificates/{id}")
    public CertificateResponse getCertificateById(@PathVariable String id) {
        return certificateService.getCertificateById(id);
    }

    @PostMapping("/api/admin/certificates")
    public ResponseEntity<CertificateResponse> createCertificate(
        @Valid @RequestBody CertificateRequest request
    ) {
        CertificateResponse createdCertificate = certificateService.createCertificate(request);
        return ResponseEntity
            .created(URI.create("/api/certificates/" + createdCertificate.id()))
            .body(createdCertificate);
    }

    @PutMapping("/api/admin/certificates/{id}")
    public CertificateResponse updateCertificate(
        @PathVariable String id,
        @Valid @RequestBody CertificateRequest request
    ) {
        return certificateService.updateCertificate(id, request);
    }

    @DeleteMapping("/api/admin/certificates/{id}")
    public ResponseEntity<Void> deleteCertificate(@PathVariable String id) {
        certificateService.deleteCertificate(id);
        return ResponseEntity.noContent().build();
    }
}
