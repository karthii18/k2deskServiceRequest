package com.ideaux.kdesk.service_request.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class SmsService {

    @Value("${sms.api.url:http://retailsms.nettyfish.com/api/mt/SendSMS}")
    private String smsApiUrl;

    @Value("${sms.api.user:KDESKINNOVATIONS}")
    private String smsUser;

    @Value("${sms.api.password:Netty@25}")
    private String smsPassword;

    @Value("${sms.api.senderid:KDESKI}")
    private String smsSenderId;

    private final RestTemplate restTemplate;

    public SmsService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }


    public boolean sendIntimation(String phoneNumber) {
        try {
            String messageText = String.format(
                    "Reminder: Please click Mark As Completed button to complete your task in the K2DESK app."
            );
            if(phoneNumber.contains("+"))
                phoneNumber=phoneNumber.replace("+","");

            // URL encode each parameter
            String encodedUser = URLEncoder.encode(smsUser, StandardCharsets.UTF_8);
            String encodedPassword = URLEncoder.encode(smsPassword, StandardCharsets.UTF_8);
            String encodedSenderId = URLEncoder.encode(smsSenderId, StandardCharsets.UTF_8);
            String encodedText = URLEncoder.encode(messageText, StandardCharsets.UTF_8);
            String encodedPhone = URLEncoder.encode(phoneNumber, StandardCharsets.UTF_8);

            // Build the URL with encoded parameters
            String url = String.format(
                    "%s?user=%s&password=%s&senderid=%s&channel=Trans&DCS=0&flashsms=0&number=%s&text=%s&route=4",
                    smsApiUrl, encodedUser, encodedPassword, encodedSenderId, encodedPhone, encodedText
            );

            // Make the request
            URI uri = new URI(url);
            String response = restTemplate.getForObject(uri, String.class);

            log.info("SMS sent to {} with response: {}", phoneNumber, response);
            return true;

        } catch (Exception e) {
            log.error("SMS exception", e);
            return false;
        }
    }


    public boolean sendIntimationToProvider(String phoneNumber) {
        try {
            String messageText = String.format(
                    "Reminder: Kindly pay the commission for the completed task in the K2DESK app."
            );
            if(phoneNumber.contains("+"))
                phoneNumber=phoneNumber.replace("+","");

            // URL encode each parameter
            String encodedUser = URLEncoder.encode(smsUser, StandardCharsets.UTF_8);
            String encodedPassword = URLEncoder.encode(smsPassword, StandardCharsets.UTF_8);
            String encodedSenderId = URLEncoder.encode(smsSenderId, StandardCharsets.UTF_8);
            String encodedText = URLEncoder.encode(messageText, StandardCharsets.UTF_8);
            String encodedPhone = URLEncoder.encode(phoneNumber, StandardCharsets.UTF_8);

            // Build the URL with encoded parameters
            String url = String.format(
                    "%s?user=%s&password=%s&senderid=%s&channel=Trans&DCS=0&flashsms=0&number=%s&text=%s&route=4",
                    smsApiUrl, encodedUser, encodedPassword, encodedSenderId, encodedPhone, encodedText
            );

            // Make the request
            URI uri = new URI(url);
            String response = restTemplate.getForObject(uri, String.class);

            log.info("SMS sent to {} with response: {}", phoneNumber, response);
            return true;

        } catch (Exception e) {
            log.error("SMS exception", e);
            return false;
        }
    }
}
