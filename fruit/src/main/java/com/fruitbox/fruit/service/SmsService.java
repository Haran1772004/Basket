package com.fruitbox.fruit.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SmsService {

    private static final Logger log = LoggerFactory.getLogger(SmsService.class);

    @Value("${twilio.account.sid}")
    private String accountSid;

    @Value("${twilio.auth.token}")
    private String authToken;

    @Value("${twilio.phone.number}")
    private String fromPhoneNumber;

    // This runs automatically exactly once when Spring Boot starts up
    @PostConstruct
    public void init() {
        if (!"your_account_sid_here".equals(accountSid)) {
            Twilio.init(accountSid, authToken);
            log.info("Twilio initialized successfully.");
        } else {
            log.warn("Twilio credentials not set. SMS will be simulated.");
        }
    }

    public void sendSms(String toPhoneNumber, String messageBody) {
        try {
            if ("your_account_sid_here".equals(accountSid)) {
                // If you haven't set up Twilio yet, just print to the console
                log.info("SIMULATING SMS TO [{}]: {}", toPhoneNumber, messageBody);
                return;
            }

            Message message = Message.creator(
                    new PhoneNumber(toPhoneNumber),
                    new PhoneNumber(fromPhoneNumber),
                    messageBody
            ).create();
            
            log.info("Real SMS sent successfully. SID: {}", message.getSid());
            
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", toPhoneNumber, e.getMessage());
        }
    }
}