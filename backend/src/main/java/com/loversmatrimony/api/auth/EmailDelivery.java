package com.loversmatrimony.api.auth;

public interface EmailDelivery {
    void send(String recipient, String subject, String body);
}
