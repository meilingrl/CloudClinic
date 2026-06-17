package com.neusoft.cloudclinic.registration.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    @Qualifier("billingRestClient")
    public RestClient billingRestClient(BillingClientProperties properties) {
        return RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }

    @Bean
    @Qualifier("patientRestClient")
    public RestClient patientRestClient(PatientClientProperties properties) {
        return RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }
}
