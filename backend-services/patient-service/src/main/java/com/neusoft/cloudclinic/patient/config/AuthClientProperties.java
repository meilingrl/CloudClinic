package com.neusoft.cloudclinic.patient.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cloudclinic.patient.auth")
public class AuthClientProperties {
    private String baseUrl = "http://auth-service:8101";
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
}
