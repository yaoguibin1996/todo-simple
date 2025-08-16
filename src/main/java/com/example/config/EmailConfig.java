package com.example.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author ygb
 */
@Component
@ConfigurationProperties(prefix = "email")
public class EmailConfig {

    private Sender sender = new Sender();

    public static class Sender {
        private String address;
        private String authCode;

        // getter和setter方法
        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getAuthCode() {
            return authCode;
        }

        public void setAuthCode(String authCode) {
            this.authCode = authCode;
        }
    }

    // getter和setter方法
    public Sender getSender() {
        return sender;
    }

    public void setSender(Sender sender) {
        this.sender = sender;
    }
}
