package com.neusoft.cloudclinic.patient.controller;

import com.neusoft.cloudclinic.common.exception.GlobalExceptionHandler;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.patient.application.PreConsultationApplicationService;
import com.neusoft.cloudclinic.patient.domain.AiCallStatus;
import com.neusoft.cloudclinic.patient.domain.TriageUrgency;
import com.neusoft.cloudclinic.patient.dto.TriageResultResponse;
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
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TriageCompatController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = {
        TriageCompatController.class,
        GlobalExceptionHandler.class,
        TriageCompatControllerTest.CurrentUserResolverConfig.class
})
class TriageCompatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PreConsultationApplicationService preConsultationApplicationService;

    @Test
    void consultBindsBodyAndWrapsResult() throws Exception {
        when(preConsultationApplicationService.compatConsult(isNull(), any())).thenReturn(triage());

        mockMvc.perform(post("/api/triage/consult")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"chiefComplaint\":\"发热\",\"symptomDescription\":\"咳嗽三天\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.departmentName").isNotEmpty());
    }

    @Test
    void consultWithJwtBindsCurrentUser() throws Exception {
        when(preConsultationApplicationService.compatConsult(eq(CurrentUserResolverConfig.TEST_USER), any()))
                .thenReturn(triage());

        mockMvc.perform(post("/api/triage/consult")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"chiefComplaint\":\"发热\"}"))
                .andExpect(status().isOk());

        verify(preConsultationApplicationService).compatConsult(eq(CurrentUserResolverConfig.TEST_USER), any());
    }

    private TriageResultResponse triage() {
        return new TriageResultResponse(1L, 1L, "全科", List.of(), "reason", TriageUrgency.MEDIUM,
                "门诊", "summary", "mock-ai-1", AiCallStatus.DEGRADED, "v1", "rag");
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
