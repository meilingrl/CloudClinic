package com.neusoft.cloudclinic.patient.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.http.MediaType;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class JsonAuthenticationEntryPointTest {

    @Test
    void commenceReturnsAuthRequiredJson() throws Exception {
        JsonAuthenticationEntryPoint entryPoint = new JsonAuthenticationEntryPoint(
                new ObjectMapper().registerModule(new JavaTimeModule()));
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(new MockHttpServletRequest(), response, mock(AuthenticationException.class));

        assertThat(response.getStatus()).isEqualTo(ErrorCode.AUTH_REQUIRED.httpStatus().value());
        assertThat(response.getContentAsString()).contains("AUTH_REQUIRED");
        assertThat(response.getContentType()).startsWith(MediaType.APPLICATION_JSON_VALUE);
    }
}
