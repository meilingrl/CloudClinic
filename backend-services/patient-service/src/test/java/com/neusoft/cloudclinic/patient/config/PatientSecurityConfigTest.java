package com.neusoft.cloudclinic.patient.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PatientSecurityConfigTest.HealthEndpoint.class)
@AutoConfigureMockMvc
@ContextConfiguration(classes = {
        PatientSecurityConfig.class,
        PatientSecurityConfigTest.MockConfig.class,
        PatientSecurityConfigTest.HealthEndpoint.class
})
class PatientSecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void actuatorHealthAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk());
    }

    @Test
    void patientCompatApiGroupMatches() {
        assertThat(new Knife4jConfig().patientCompatApi().getGroup()).isEqualTo("患者入口兼容接口");
    }

    @Test
    void triageCompatApiGroupMatches() {
        assertThat(new Knife4jConfig().triageCompatApi().getGroup()).isEqualTo("智能分诊兼容接口");
    }

    @Test
    void patientProfileApiGroupMatches() {
        assertThat(new Knife4jConfig().patientProfileApi().getGroup()).isEqualTo("患者档案与预问诊接口");
    }

    @Test
    void patientInternalApiGroupMatches() {
        assertThat(new Knife4jConfig().patientInternalApi().getGroup()).isEqualTo("患者内部接口");
    }

    @TestConfiguration
    static class MockConfig {
        @Bean
        ObjectMapper objectMapper() {
            return new ObjectMapper().registerModule(new JavaTimeModule());
        }
    }

    @RestController
    static class HealthEndpoint {
        @GetMapping("/actuator/health")
        String health() {
            return "UP";
        }
    }
}
