package com.neusoft.cloudclinic.billing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cloudclinic.billing.medical-tech")
public class MedicalTechClientProperties {

    private String baseUrl = "http://medical-tech-service:8106";

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
}
