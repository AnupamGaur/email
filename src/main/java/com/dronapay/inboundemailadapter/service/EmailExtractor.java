package com.dronapay.inboundemailadapter.service;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.mail.util.MimeMessageParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.internet.MimeBodyPart;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailExtractor {
    @Value("${correlation.id.name}")
    private String correlationIdName;

    // @Value("#{'${email.subject.regex.list}'.split(';')}")
    // private List<String> subjectRegexString;

    @Value("${email.id}")
    private String emailId;

    // private List<Pattern> subjectRegexPattern = new ArrayList<>();

    // public boolean isSubjectMatching(String subject) {
    //     for (Pattern regex : subjectRegexPattern) {
    //         if (regex.matcher(subject).matches()) {
    //             log.info("Subject matches regex : " + regex.pattern());
    //             return true;
    //         }
    //     }
    //     return false;
    // }

    // @PostConstruct
    // public void loadRegex() {
    //     for (String regString : subjectRegexString) {
    //         System.out.println("regex pattern string from properties " + regString);
    //         Pattern pattern = Pattern.compile(regString);
    //         subjectRegexPattern.add(pattern);
    //     }
    //     // Pattern pattern = Pattern.compile(".*TransactionId#:.+ \\| Hold on Identified
    //     // Risky Transaction");
    //     // subjectRegexPattern.add(pattern);
    //     // Pattern pattern2 = Pattern.compile(".*TransactionId#:.+ \\| Request for
    //     // Information Regarding Identified Risky Transaction");
    //     // subjectRegexPattern.add(pattern2);
    // }

    public String getCorrelationId(String subject) throws MessagingException {
        String correlationId = StringUtils.substringBetween(subject, correlationIdName, " ");
        return correlationId;
    }

    public String getAllPlainTextParts(Part part) throws MessagingException, IOException {
        StringBuilder plainText = new StringBuilder();

        if (part.isMimeType("text/plain")) {
            plainText.append(part.getContent()).append("\n");
        } else if (part.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) part.getContent();
            int count = multipart.getCount();
            for (int i = 0; i < count; i++) {
                BodyPart bodyPart = multipart.getBodyPart(i);
                plainText.append(getAllPlainTextParts(bodyPart));
            }
        }

        return plainText.toString();
    }

    public List<String> downloadAttachments(Message message, String saveDir)
            throws MessagingException, IOException {
        List<String> attachments = new ArrayList<>();

        Multipart multiPart = (Multipart) message.getContent();

        int numberOfParts = multiPart.getCount();
        for (int partCount = 0; partCount < numberOfParts; partCount++) {
            MimeBodyPart part = (MimeBodyPart) multiPart.getBodyPart(partCount);
            if (Part.ATTACHMENT.equalsIgnoreCase(part.getDisposition())) {
                System.out.println("index " + partCount);
                String filePath = saveDir + File.separator + part.getFileName();
                part.saveFile(filePath);
                attachments.add(filePath);
            }
        }

        if (attachments.size() == 0) {
            log.info("No attachments found");
        }
        return attachments;
    }

    public String extractLatestReply(String body) {
        String[] parts = body.split("\n");
        int demLine = 0;
        while(demLine < parts.length) {
            if(parts[demLine].contains(emailId)) {
                break;
            }
            demLine++;
        }

        StringBuilder latest = new StringBuilder();
        for(int i = 0; i < demLine; i++) {
            System.out.println("Part " + parts[i]);
            latest = latest.append(parts[i]);
            if(i < demLine - 1) {
                latest = latest.append("\n");
            }
        }
        return latest.toString();
    }
}