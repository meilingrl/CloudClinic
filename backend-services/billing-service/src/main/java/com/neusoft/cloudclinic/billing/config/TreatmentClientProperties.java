package com.neusoft.cloudclinic.billing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cloudclinic.billing.treatment")
public class TreatmentClientProperties {

    private String baseUrl = "http://treatment-service:8107";

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
}
