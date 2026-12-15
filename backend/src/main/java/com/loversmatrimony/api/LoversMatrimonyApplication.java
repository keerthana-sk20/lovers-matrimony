package com.loversmatrimony.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class LoversMatrimonyApplication {
    public static void main(String[] args) {
        SpringApplication.run(LoversMatrimonyApplication.class, args);
    }
}
