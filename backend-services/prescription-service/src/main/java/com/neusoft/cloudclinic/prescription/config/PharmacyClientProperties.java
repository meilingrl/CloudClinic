package com.neusoft.cloudclinic.prescription.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cloudclinic.prescription.pharmacy")
public class PharmacyClientProperties {

    private String baseUrl = "http://pharmacy-service:8110";

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
}
