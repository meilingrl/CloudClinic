package com.neusoft.cloudclinic.auth.dto;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InternalPatientLoginRequestTest {

    @Test
    void fieldReadWriteAuthUsername() {
        InternalPatientLoginRequest req = new InternalPatientLoginRequest();
        req.setAuthUsername("patient_user");
        assertThat(req.getAuthUsername()).isEqualTo("patient_user");
    }

    @Test
    void fieldReadWritePassword() {
        InternalPatientLoginRequest req = new InternalPatientLoginRequest();
        req.setPassword("pass");
        assertThat(req.getPassword()).isEqualTo("pass");
    }

    @Test
    void fieldReadWritePatientId() {
        InternalPatientLoginRequest req = new InternalPatientLoginRequest();
        req.setPatientId(100L);
        assertThat(req.getPatientId()).isEqualTo(100L);
    }

    @Test
    void fieldReadWriteTraceId() {
        InternalPatientLoginRequest req = new InternalPatientLoginRequest();
        req.setTraceId("trace-1");
        assertThat(req.getTraceId()).isEqualTo("trace-1");
    }

    @Test
    void defaultValuesAreNull() {
        InternalPatientLoginRequest req = new InternalPatientLoginRequest();
        assertThat(req.getAuthUsername()).isNull();
        assertThat(req.getPassword()).isNull();
        assertThat(req.getPatientId()).isNull();
        assertThat(req.getTraceId()).isNull();
    }
}
