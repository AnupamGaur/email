package com.dronapay.inboundemailadapter.service.RepositoryService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dronapay.inboundemailadapter.model.EmailAuditTrail;
import com.dronapay.inboundemailadapter.repository.EmailAuditTrailRepository;

@Service
public class EmailAuditService {
    @Autowired
    private EmailAuditTrailRepository emailAuditTrailRepository;

    public EmailAuditTrail findByCorrelationId(String correlationId) throws Exception {
        return emailAuditTrailRepository.findTopByCorrelationIdOrderByAuditIdDesc(correlationId).orElse(null);
    }

    public void save(EmailAuditTrail email) {
        emailAuditTrailRepository.save(email);
    }
}
