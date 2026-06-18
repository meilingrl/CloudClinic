package com.neusoft.cloudclinic.prescription.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    @Qualifier("pharmacyRestClient")
    public RestClient pharmacyRestClient(PharmacyClientProperties properties) {
        return RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }

    @Bean
    @Qualifier("billingRestClient")
    public RestClient billingRestClient(BillingClientProperties properties) {
        return RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }
}
