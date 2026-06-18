package com.neusoft.cloudclinic.registration.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    @Qualifier("billingRestClient")
    public RestClient billingRestClient(BillingClientProperties properties, ObjectMapper objectMapper) {
        return restClient(properties.getBaseUrl(), objectMapper);
    }

    @Bean
    @Qualifier("patientRestClient")
    public RestClient patientRestClient(PatientClientProperties properties, ObjectMapper objectMapper) {
        return restClient(properties.getBaseUrl(), objectMapper);
    }

    @Bean
    @Qualifier("outpatientRestClient")
    public RestClient outpatientRestClient(OutpatientClientProperties properties, ObjectMapper objectMapper) {
        return restClient(properties.getBaseUrl(), objectMapper);
    }

    @Bean
    @Qualifier("catalogRestClient")
    public RestClient catalogRestClient(CatalogClientProperties properties, ObjectMapper objectMapper) {
        return restClient(properties.getBaseUrl(), objectMapper);
    }

    private RestClient restClient(String baseUrl, ObjectMapper objectMapper) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .messageConverters(converters -> {
                    converters.removeIf(MappingJackson2HttpMessageConverter.class::isInstance);
                    converters.add(new MappingJackson2HttpMessageConverter(objectMapper));
                })
                .build();
    }
}
