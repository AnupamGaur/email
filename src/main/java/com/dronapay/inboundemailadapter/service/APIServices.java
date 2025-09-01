package com.dronapay.inboundemailadapter.service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class APIServices {

    @Value("${uiserver.url}")
    private String uiserverUrl;

    @Value("${uiserver.client.id}")
    private String clientId;

    @Value("${uiserver.client.secret}")
    private String clientSecret;

    @Value("${uiserver.auth.type}")
    private String uiserverAuthType;

    @Value("${uiserver.apikey}")
    private String uiserverApikey;

    public void invokeUIServerCallback(String correlationid, String subject, String body, List<String> attachments,
            String token) throws IOException {
        // Create the form-data with attachments using MultipartEntityBuilder
        MultipartEntityBuilder builder = MultipartEntityBuilder.create();
        Map<String, Object> emailResponse = new HashMap<>();
        emailResponse.put("subject", subject);
        emailResponse.put("body", body);
        emailResponse.put("correlation_key", correlationid);
        ObjectMapper objectMapper = new ObjectMapper();
        String emailResponseString = "";
        emailResponseString = objectMapper.writeValueAsString(emailResponse);

        builder.addTextBody("response", emailResponseString, ContentType.APPLICATION_JSON);
        log.info("Base URL is " + uiserverUrl + " emailresponse is " + emailResponseString);
        for (String filePath : attachments) {
            File file = new File(filePath);
            log.info("Adding attachment " + filePath);
            try (FileInputStream fileInputStream = new FileInputStream(file)) {
                builder.addBinaryBody("attachments", file, ContentType.APPLICATION_OCTET_STREAM, file.getName());
            }
        }
        // Set the form-data entity

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {

            // Create an HttpPost request
            HttpPost httpPost = new HttpPost(uiserverUrl + "/api/v1/camunda-rest/callback/send-message");
            
            if(uiserverAuthType.equalsIgnoreCase("apikey")) {
                httpPost.setHeader("X-API-Key", uiserverApikey);
            } else {
                httpPost.setHeader("Authorization", "Bearer " + token);
            }
            HttpEntity entity = builder.build();
            httpPost.setEntity(entity);

            log.info("Request body to UIServer " + emailResponseString);
            // Execute the request and handle the response
            int status = 0;
            try (CloseableHttpResponse response = httpClient.execute(httpPost)) {
                String responsebody = EntityUtils.toString(response.getEntity());
                status = response.getStatusLine().getStatusCode();
                log.info("Response code from UIServer callback API, status : " + status + " response body " + responsebody);
            }
        }
    }

    public String getAuthTokenFromUIServer() throws IOException {
        String token = null;
        if(uiserverAuthType.equalsIgnoreCase("apikey")) {
            return token;
        }
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost tokenPost = new HttpPost(uiserverUrl + "/api/v1/client/token");
            Map<String, Object> authReq = new HashMap<>();
            authReq.put("clientid", clientId);
            authReq.put("clientsecret", clientSecret);
            ObjectMapper objectMapper = new ObjectMapper();
            String authReqString = objectMapper.writeValueAsString(authReq);
            tokenPost.setEntity(new StringEntity(authReqString));
            tokenPost.setHeader("Content-Type", "application/json");
            log.info("Request to UIServer for auth token " + authReqString);
            int status = 0;
            try (CloseableHttpResponse response = httpClient.execute(tokenPost)) {
                status = response.getStatusLine().getStatusCode();
                log.info("Response code from UIServer token API is " + status);
                String tokenRes = EntityUtils.toString(response.getEntity());
                if (status == HttpStatus.SC_OK) {
                    JsonNode obj = objectMapper.readTree(tokenRes);
                    token = obj.get("token").asText();
                } else {
                    log.error("Response from UIServer for token API " + tokenRes);
                }
            }
        }
        return token;
    }
}
