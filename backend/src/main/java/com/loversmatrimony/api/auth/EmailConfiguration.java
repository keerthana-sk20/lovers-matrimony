package com.loversmatrimony.api.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

@Configuration
public class EmailConfiguration {
    private static final Logger log = LoggerFactory.getLogger(EmailConfiguration.class);

    @Bean
    @ConditionalOnProperty(name = "app.mail.mode", havingValue = "console", matchIfMissing = true)
    EmailDelivery consoleEmailDelivery(@Value("${app.public-base-url}") String baseUrl) {
        return (recipient, subject, body) ->
                log.info("Development-only email for {}: {} — {}", recipient, subject, body.replace("{{baseUrl}}", baseUrl));
    }

    @Bean
    @ConditionalOnProperty(name = "app.mail.mode", havingValue = "smtp")
    EmailDelivery smtpEmailDelivery(JavaMailSender mailSender,
                                    @Value("${spring.mail.username:}") String fromAddress,
                                    @Value("${app.public-base-url}") String baseUrl) {
        return (recipient, subject, body) -> {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body.replace("{{baseUrl}}", baseUrl));
            mailSender.send(message);
        };
    }
}
