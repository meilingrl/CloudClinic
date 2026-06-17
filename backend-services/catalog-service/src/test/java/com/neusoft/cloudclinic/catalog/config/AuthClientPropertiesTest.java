package com.neusoft.cloudclinic.catalog.config;

import com.neusoft.cloudclinic.catalog.infrastructure.auth.AuthServiceClientConfig;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;

class AuthClientPropertiesTest {

    @Test
    void defaultBaseUrlAndRestClientConfigAreUsableWithoutComponentScanAssumptions() {
        AuthClientProperties properties = new AuthClientProperties();
        RestClient restClient = new AuthServiceClientConfig().authRestClient(properties);

        assertThat(properties.getBaseUrl()).isEqualTo("http://auth-service:8101");
        assertThat(restClient).isNotNull();
    }
}
