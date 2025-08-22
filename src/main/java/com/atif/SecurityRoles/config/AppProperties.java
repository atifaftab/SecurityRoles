package com.atif.SecurityRoles.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.security")
@Getter
@Setter
public class AppProperties {
    private String accessSecret;
    private String refreshSecret;
    private long accessTtlSeconds;
    private long refreshTtlSeconds;
    // getters/setters
}