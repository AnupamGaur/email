package com.dronapay.inboundemailadapter;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import org.apache.http.client.ClientProtocolException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.dronapay.inboundemailadapter.service.APIServices;
import com.dronapay.inboundemailadapter.service.EmailProcessor;
import com.dronapay.inboundemailadapter.service.OutlookOauth2;
import com.dronapay.inboundemailadapter.util.SearchFilter;

import jakarta.mail.Flags;
import jakarta.mail.Folder;
import jakarta.mail.Message;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.search.AndTerm;
import jakarta.mail.search.FlagTerm;
import jakarta.mail.search.SubjectTerm;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class FetchEmails {
    @Autowired
    private EmailProcessor processEmail;

    @Value("${mail.store.protocol}")
    private String mailStoreProtocol;
    
    @Value("${mail.imap.host}")
    private String mailImapHost;

    @Value("${mail.imap.port}")
    private String mailImapPort;

    @Value("${mail.imap.ssl.enable}")
    private String mailImapSslEnable;

    @Value("${mail.imap.starttls.enable}")
    private String mailImapStarttlsEnable;

    @Value("${mail.imap.auth}")
    private String mailImapAuth;
    
    @Value("${email.id}")
    private String emailId;
    
    @Value("${email.password}")
    private String emailPassword;

    @Value("${imap.debug}")
    private Boolean imapDebug;

    @Value("${imap.auth.provider.type}")
    private String imapAuthProviderType;

    @Value("${mail.imap.connectiontimeout}")
    private String mailImapConnectionTimeout;

    @Value("${mail.imap.timeout}")
    private String mailImapTimeout;

    @Value("${mail.imap.writetimeout}")
    private String mailImapWriteTimeout;

    @Autowired
    private OutlookOauth2 outlookOauth2;

    @Autowired
    private SearchFilter searchFilter;

    @Scheduled(fixedRateString = "${poll.imap.in.seconds}", timeUnit = TimeUnit.SECONDS)
    public void fetchTask() {
        log.info("Polling started....");
        Properties props = new Properties();
        props.setProperty("mail.store.protocol", mailStoreProtocol);
        props.setProperty("mail.imap.host", mailImapHost);
        props.setProperty("mail.imap.port", mailImapPort);
        props.setProperty("mail.imap.ssl.enable", mailImapSslEnable);
        props.setProperty("mail.imap.starttls.enable", mailImapStarttlsEnable);
        props.setProperty("mail.imap.auth", mailImapAuth);
        props.setProperty("mail.imap.connectiontimeout", mailImapConnectionTimeout);
        props.setProperty("mail.imap.timeout", mailImapTimeout);
        props.setProperty("mail.imap.writetimeout", mailImapWriteTimeout);

        if(imapAuthProviderType.equalsIgnoreCase("oauth2")) {
            log.info("Using oauth2 authentication mechanism of outlook");
            props.put("mail.imap.ssl.enable", "true");
            props.put("mail.imap.sasl.enable", "true");
            props.put("mail.imap.sasl.mechanisms", "XOAUTH2");
            props.put("mail.imap.auth.login.disable", "true");
            props.put("mail.imap.auth.plain.disable", "true");
            try {
                emailPassword = outlookOauth2.getAuthToken();
            } catch (Exception e){
                log.error("Exiting...Exception while fetching oauth2 token from outlook " + e);
                return;
            }
        } else {
            log.info("Using basic authentication mechanism");
        }


        try {
            Session session = Session.getInstance(props);
            session.setDebug(imapDebug);
            Store store = session.getStore(mailStoreProtocol);
            store.connect(emailId, emailPassword);
            Folder folder = store.getFolder("INBOX");
            folder.open(Folder.READ_WRITE);
            int messageCount = folder.getMessageCount();
            log.info("Total emails in inbox: " + messageCount + " for email id " + emailId);
            Message[] messages = folder.search(searchFilter.getSearchTerm());
            log.info("Number of unread emails in inbox: " + messages.length);
            String token = null;
            // if(messages.length > 0) {
            //     try {
            //         token = apiServices.getAuthTokenFromUIServer();
            //         System.out.println("token from uiserver is " + token);
            //     } catch (Exception e) {
            //         log.error("Error while invoking token API from UIServer " + e.toString());
            //     }
            // }
            for (Message message : messages) {
                try {
                    processEmail.processEmail(message);
                } catch (Exception e) {
                    log.error("Error during processing email " + e.toString());
                }
                message.setFlag(Flags.Flag.SEEN, true);
            }
            folder.close(false);
            store.close();
        } catch (Exception e) {
            log.error("Error during polling imap server " + e);
        }
    }
}
