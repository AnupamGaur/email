package com.dronapay.inboundemailadapter.service;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.dronapay.inboundemailadapter.model.EmailAuditTrail;
import com.dronapay.inboundemailadapter.service.RepositoryService.EmailAuditService;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailProcessor {
    @Value("${download.dir}")
    private String downloadDir;

    @Autowired
    private EmailExtractor emailExtractor;

    @Autowired
    private EmailAuditService emailAuditService;

    @Autowired
    private APIServices apiServices;

    public void processEmail(Message message) throws Exception {
        String subject = message.getSubject();

        log.info("Subject: " + subject);
        // if(!emailExtractor.isSubjectMatching(subject)) {
        // log.info("Subject does not match any configured pattern..email processing
        // skipped");
        // return;
        // }
        String body = "";
        List<String> attachments;
        String correlationId = emailExtractor.getCorrelationId(subject);
        if (correlationId != null && !correlationId.isBlank() && !correlationId.isEmpty()) {
            log.info("Correlation id found " + correlationId);

            EmailAuditTrail email = emailAuditService.findByCorrelationId(correlationId);
            if (email == null) {
                log.info("Processing stopped..No entry found in audit table for correlation key " + correlationId);
                return;
            }
            if (email.getResponseTimeStamp() != null) {
                log.info("Processing stopped..Response already received for correlation key " + correlationId);
                return;
            }

            if (!subject.contains(email.getSentSubject())) {
                log.info("Processing stopped...Subject of response does not match subject of latest email sent");
                return;
            }
            email.setResponseSubject(subject);
            // String bodyTrail = emailExtractor.getAllPlainTextParts(message);
            // log.info("Body with trail is\n" + bodyTrail);
            // body = emailExtractor.extractLatestReply(bodyTrail);
            // log.info("Extracted latest reply body is\n" + body);
            String saveDirPath = downloadDir + File.separator + correlationId;
            File saveFolder = new File(saveDirPath);
            saveFolder.mkdirs();
            attachments = emailExtractor.downloadAttachments(message, saveDirPath);
            email.setResponseBody(body);
            email.setResponseAttachments(attachments.toArray(new String[0]));
            email.setResponseTimeStamp(new Date());
            email.setProcessingStatus(2);
            emailAuditService.save(email);
            String token = apiServices.getAuthTokenFromUIServer();
            apiServices.invokeUIServerCallback(correlationId, subject, body, attachments, token);
            attachments.stream().forEach(System.out::println);
        } else {
            log.info("Correlation id not present in subject, email processing skipped");
        }
    }
}
