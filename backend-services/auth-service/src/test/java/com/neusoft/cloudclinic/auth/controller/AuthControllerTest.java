package com.neusoft.cloudclinic.auth.controller;

import com.neusoft.cloudclinic.auth.application.AuthApplicationService;
import com.neusoft.cloudclinic.auth.dto.CurrentUserResponse;
import com.neusoft.cloudclinic.auth.dto.LoginRequest;
import com.neusoft.cloudclinic.auth.dto.LoginResponse;
import com.neusoft.cloudclinic.auth.dto.PermissionResponse;
import com.neusoft.cloudclinic.auth.dto.RefreshResponse;
import com.neusoft.cloudclinic.auth.dto.SwitchRoleResponse;
import com.neusoft.cloudclinic.common.exception.GlobalExceptionHandler;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = {
        AuthController.class,
        GlobalExceptionHandler.class,
        AuthControllerTest.CurrentUserResolverConfig.class
})
class AuthControllerTest {

    private static final String USER_TOKEN = "Bearer user-token";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthApplicationService authApplicationService;

    @Test
    void loginEndpointBindsPostBodyValidatesAndWrapsResult() throws Exception {
        LoginResponse response = new LoginResponse();
        response.setAccessToken("access");
        response.setRefreshToken("refresh");
        response.setTokenType("Bearer");
        response.setExpiresIn(3600);
        response.setActiveRole("DOCTOR");
        response.setRoles(Set.of("DOCTOR"));
        when(authApplicationService.login(any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("""
                                {
                                  "username": "doctor",
                                  "password": "pass",
                                  "loginType": "STAFF",
                                  "activeRole": "DOCTOR"
                                }
                                """)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.accessToken").value("access"))
                .andExpect(jsonPath("$.data.activeRole").value("DOCTOR"));

        ArgumentCaptor<LoginRequest> requestCaptor = ArgumentCaptor.forClass(LoginRequest.class);
        verify(authApplicationService).login(requestCaptor.capture());
        assertThat(requestCaptor.getValue().getLoginType()).isEqualTo("STAFF");
        assertThat(requestCaptor.getValue().getActiveRole()).isEqualTo("DOCTOR");
        mockMvc.perform(get("/api/auth/login"))
                .andExpect(status().isInternalServerError())
                .andExpect(result -> assertThat(result.getResolvedException())
                        .isInstanceOf(HttpRequestMethodNotSupportedException.class));
    }

    @Test
    void loginValidationFailureReturnsResultErrorWithoutCallingApplication() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("""
                                {
                                  "username": "",
                                  "password": ""
                                }
                                """)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));

        verifyNoInteractions(authApplicationService);
    }

    @Test
    void refreshEndpointBindsPostBodyAndWrapsResult() throws Exception {
        RefreshResponse response = new RefreshResponse();
        response.setAccessToken("new-access");
        response.setExpiresIn(3600);
        when(authApplicationService.refresh(any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("""
                                {
                                  "refreshToken": "refresh-token"
                                }
                                """)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.accessToken").value("new-access"));

        verify(authApplicationService).refresh(any());
    }

    @Test
    void protectedEndpointsBindCurrentUserAndWrapResults() throws Exception {
        SwitchRoleResponse switchResponse = new SwitchRoleResponse();
        switchResponse.setActiveRole("ADMIN");
        CurrentUserResponse currentUserResponse = new CurrentUserResponse();
        currentUserResponse.setAccountId(1L);
        currentUserResponse.setUsername("doctor");
        PermissionResponse permissionResponse = new PermissionResponse();
        permissionResponse.setActiveRole("DOCTOR");
        permissionResponse.setPermissions(List.of("auth.permissions"));

        when(authApplicationService.switchRole(eq(1L), any())).thenReturn(switchResponse);
        when(authApplicationService.me(1L, "DOCTOR")).thenReturn(currentUserResponse);
        when(authApplicationService.permissions(1L, "DOCTOR")).thenReturn(permissionResponse);

        mockMvc.perform(post("/api/auth/switch-role")
                        .header("Authorization", USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("""
                                {
                                  "targetRole": "ADMIN"
                                }
                                """)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.activeRole").value("ADMIN"));

        mockMvc.perform(get("/api/auth/me").header("Authorization", USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("doctor"));

        mockMvc.perform(get("/api/auth/permissions").header("Authorization", USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.permissions[0]").value("auth.permissions"));

        mockMvc.perform(post("/api/auth/logout").header("Authorization", USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));

        verify(authApplicationService).switchRole(eq(1L), any());
        verify(authApplicationService).me(1L, "DOCTOR");
        verify(authApplicationService).permissions(1L, "DOCTOR");
        verify(authApplicationService).logout(1L);
    }

    @Test
    void protectedEndpointWithoutCurrentUserMapsToAuthRequiredResult() throws Exception {
        mockMvc.perform(post("/api/auth/switch-role")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("""
                                {
                                  "targetRole": "DOCTOR"
                                }
                                """)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_REQUIRED"));
    }

    @Test
    void protectedEndpointValidationFailureUsesGlobalResultContract() throws Exception {
        mockMvc.perform(post("/api/auth/switch-role")
                        .header("Authorization", USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("""
                                {
                                  "targetRole": ""
                                }
                                """)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    private String json(String value) {
        return value;
    }

    @TestConfiguration
    static class CurrentUserResolverConfig implements WebMvcConfigurer {

        @Override
        public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
            resolvers.add(new HandlerMethodArgumentResolver() {
                @Override
                public boolean supportsParameter(MethodParameter parameter) {
                    return parameter.hasParameterAnnotation(CurrentUser.class)
                            && parameter.getParameterType().equals(CurrentUserInfo.class);
                }

                @Override
                public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
                        NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
                    HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
                    if (request == null || !USER_TOKEN.equals(request.getHeader("Authorization"))) {
                        return null;
                    }
                    return new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR"), null,
                            10L, 20L, 30L, "default", 0L, 0L);
                }
            });
        }
    }
}
