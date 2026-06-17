package com.neusoft.cloudclinic.auth.dto;

import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InternalPatientLoginResponseTest {

    @Test
    void fieldReadWriteAccessToken() {
        InternalPatientLoginResponse response = new InternalPatientLoginResponse();
        response.setAccessToken("access");
        assertThat(response.getAccessToken()).isEqualTo("access");
    }

    @Test
    void fieldReadWriteRefreshToken() {
        InternalPatientLoginResponse response = new InternalPatientLoginResponse();
        response.setRefreshToken("refresh");
        assertThat(response.getRefreshToken()).isEqualTo("refresh");
    }

    @Test
    void fieldReadWriteTokenType() {
        InternalPatientLoginResponse response = new InternalPatientLoginResponse();
        response.setTokenType("Bearer");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
    }

    @Test
    void fieldReadWriteExpiresIn() {
        InternalPatientLoginResponse response = new InternalPatientLoginResponse();
        response.setExpiresIn(1800);
        assertThat(response.getExpiresIn()).isEqualTo(1800);
    }

    @Test
    void fieldReadWriteActiveRole() {
        InternalPatientLoginResponse response = new InternalPatientLoginResponse();
        response.setActiveRole("PATIENT");
        assertThat(response.getActiveRole()).isEqualTo("PATIENT");
    }

    @Test
    void fieldReadWriteRoles() {
        InternalPatientLoginResponse response = new InternalPatientLoginResponse();
        response.setRoles(Set.of("PATIENT"));
        assertThat(response.getRoles()).containsExactly("PATIENT");
    }

    @Test
    void fieldReadWritePermissionsVersion() {
        InternalPatientLoginResponse response = new InternalPatientLoginResponse();
        response.setPermissionsVersion(3);
        assertThat(response.getPermissionsVersion()).isEqualTo(3);
    }

    @Test
    void fieldReadWriteTokenVersion() {
        InternalPatientLoginResponse response = new InternalPatientLoginResponse();
        response.setTokenVersion(5);
        assertThat(response.getTokenVersion()).isEqualTo(5);
    }
}
