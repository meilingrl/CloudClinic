package com.neusoft.cloudclinic.patient.controller;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.exception.GlobalExceptionHandler;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.patient.application.PatientApplicationService;
import com.neusoft.cloudclinic.patient.domain.AccountBindingStatus;
import com.neusoft.cloudclinic.patient.domain.Gender;
import com.neusoft.cloudclinic.patient.domain.PatientStatus;
import com.neusoft.cloudclinic.patient.domain.ProfileStatus;
import com.neusoft.cloudclinic.patient.dto.PatientProfileResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientProfileController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = {
        PatientProfileController.class,
        GlobalExceptionHandler.class,
        PatientProfileControllerTest.CurrentUserResolverConfig.class
})
class PatientProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientApplicationService patientApplicationService;

    @Test
    void getProfileBindsCurrentUserAndWrapsResult() throws Exception {
        when(patientApplicationService.getProfile(CurrentUserResolverConfig.TEST_USER)).thenReturn(profile("张三"));

        mockMvc.perform(get("/api/patient/profile")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.patientId").value(100));
    }

    @Test
    void getProfileWithoutCurrentUserReturnsAuthRequired() throws Exception {
        when(patientApplicationService.getProfile(null)).thenThrow(new BusinessException(ErrorCode.AUTH_REQUIRED));

        mockMvc.perform(get("/api/patient/profile"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateProfileBindsCurrentUserAndBodyAndWrapsResult() throws Exception {
        when(patientApplicationService.updateProfile(eq(CurrentUserResolverConfig.TEST_USER), any()))
                .thenReturn(profile("李四"));

        mockMvc.perform(put("/api/patient/profile")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"realName\":\"李四\",\"phone\":\"13800000002\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.realName").value("李四"));
    }

    @Test
    void updateProfileValidationFailureReturnsValidationError() throws Exception {
        mockMvc.perform(put("/api/patient/profile")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"realName\":\"\",\"phone\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    private PatientProfileResponse profile(String realName) {
        return new PatientProfileResponse(100L, "P202606170001", realName, Gender.MALE, null,
                "13800000001", null, null, null, null, null, null,
                PatientStatus.ACTIVE, ProfileStatus.INCOMPLETE, AccountBindingStatus.UNBOUND, 0L);
    }

    @TestConfiguration
    static class CurrentUserResolverConfig implements WebMvcConfigurer {
        static final String USER_TOKEN = "Bearer user-token";
        static final CurrentUserInfo TEST_USER = new CurrentUserInfo(
                1L, "PATIENT", Set.of("PATIENT"), 100L, null, null, null, "default", 0L, 0L);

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
                    return request != null && USER_TOKEN.equals(request.getHeader("Authorization")) ? TEST_USER : null;
                }
            });
        }
    }
}
