package com.neusoft.cloudclinic.billing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "cloudclinic.billing.prescription")
public class PrescriptionClientProperties {

    private String baseUrl = "http://prescription-service:8108";

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
}
