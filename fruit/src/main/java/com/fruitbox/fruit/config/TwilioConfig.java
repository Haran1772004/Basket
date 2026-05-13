package com.fruitbox.fruit.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Twilio SMS Configuration
 * 
 * Reads properties from twilio.account-sid, twilio.auth-token, twilio.phone-number
 * Used for sending SMS notifications to customers
 */
@Configuration
@ConfigurationProperties(prefix = "twilio")
@Getter
@Setter
public class TwilioConfig {
    private String accountSid;    // Maps to twilio.account-sid or twilio.account.sid
    private String authToken;     // Maps to twilio.auth-token or twilio.auth.token
    private String phoneNumber;   // Maps to twilio.phone-number or twilio.phone.number
}
