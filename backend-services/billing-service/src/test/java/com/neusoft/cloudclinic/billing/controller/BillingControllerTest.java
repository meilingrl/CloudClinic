package com.neusoft.cloudclinic.billing.controller;

import com.neusoft.cloudclinic.billing.application.BillingApplicationService;
import com.neusoft.cloudclinic.billing.domain.BillingBusinessType;
import com.neusoft.cloudclinic.billing.domain.ChargeBillStatus;
import com.neusoft.cloudclinic.billing.dto.ChargeBillResponse;
import com.neusoft.cloudclinic.billing.dto.PayChargeBillRequest;
import com.neusoft.cloudclinic.billing.dto.PaymentResponse;
import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import jakarta.servlet.http.HttpServletRequest;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BillingController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = {
        BillingController.class,
        BillingControllerTest.CurrentUserResolverConfig.class
})
class BillingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BillingApplicationService billingApplicationService;

    @Test
    void listBindsCurrentUserAndDoesNotRequirePatientIdQuery() throws Exception {
        when(billingApplicationService.listForCurrentPatient(CurrentUserResolverConfig.TEST_USER))
                .thenReturn(List.of(chargeBill()));

        mockMvc.perform(get("/api/billing/charge-bills")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(99));

        verify(billingApplicationService).listForCurrentPatient(CurrentUserResolverConfig.TEST_USER);
    }

    @Test
    void listIgnoresClientPatientIdQueryForServiceMethodSelection() throws Exception {
        when(billingApplicationService.listForCurrentPatient(CurrentUserResolverConfig.TEST_USER))
                .thenReturn(List.of(chargeBill()));

        mockMvc.perform(get("/api/billing/charge-bills?patientId=999")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN))
                .andExpect(status().isOk());

        verify(billingApplicationService).listForCurrentPatient(CurrentUserResolverConfig.TEST_USER);
        verify(billingApplicationService, never()).listByPatient(999L);
    }

    @Test
    void getBindsCurrentUserAndBillId() throws Exception {
        when(billingApplicationService.getForCurrentPatient(CurrentUserResolverConfig.TEST_USER, 99L))
                .thenReturn(chargeBill());

        mockMvc.perform(get("/api/billing/charge-bills/99")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(99));

        verify(billingApplicationService).getForCurrentPatient(CurrentUserResolverConfig.TEST_USER, 99L);
    }

    @Test
    void payBindsCurrentUserBillIdAndBody() throws Exception {
        when(billingApplicationService.payForCurrentPatient(eq(CurrentUserResolverConfig.TEST_USER), eq(99L), any()))
                .thenReturn(new PaymentResponse(100L, "PAY100", 99L, new BigDecimal("20.00"),
                        "SUCCEEDED", LocalDateTime.now()));

        mockMvc.perform(post("/api/billing/charge-bills/99/pay")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"paymentMethod\":\"MOCK_PAY\",\"operatorSource\":\"patient\",\"traceId\":\"trace\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.paymentRecordId").value(100));

        verify(billingApplicationService).payForCurrentPatient(eq(CurrentUserResolverConfig.TEST_USER), eq(99L),
                org.mockito.ArgumentMatchers.argThat((PayChargeBillRequest request) ->
                        "MOCK_PAY".equals(request.paymentMethod())
                                && "patient".equals(request.operatorSource())
                                && "trace".equals(request.traceId())));
    }

    private ChargeBillResponse chargeBill() {
        return new ChargeBillResponse(99L, "BILL99", BillingBusinessType.REGISTRATION, 10L, 7L,
                new BigDecimal("20.00"), BigDecimal.ZERO, ChargeBillStatus.UNPAID, null, 0L);
    }

    @TestConfiguration
    static class CurrentUserResolverConfig implements WebMvcConfigurer {
        static final String USER_TOKEN = "Bearer user-token";
        static final CurrentUserInfo TEST_USER = new CurrentUserInfo(
                1L, "PATIENT", Set.of("PATIENT"), 7L, null, null, null, "default", 0L, 0L);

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
