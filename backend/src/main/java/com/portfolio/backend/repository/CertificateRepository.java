package com.portfolio.backend.repository;

import com.portfolio.backend.model.Certificate;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CertificateRepository extends MongoRepository<Certificate, String> {
}
