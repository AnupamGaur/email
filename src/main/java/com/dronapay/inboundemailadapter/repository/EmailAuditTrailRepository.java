package com.dronapay.inboundemailadapter.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dronapay.inboundemailadapter.model.EmailAuditTrail;

public interface EmailAuditTrailRepository extends JpaRepository<EmailAuditTrail, Integer> {
    Optional<EmailAuditTrail> findTopByCorrelationIdOrderByAuditIdDesc(String correlationId);
    
}
