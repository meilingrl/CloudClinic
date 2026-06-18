package com.neusoft.cloudclinic.notification.controller;

import com.neusoft.cloudclinic.common.security.CurrentUser;
import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.notification.application.NotificationApplicationService;
import com.neusoft.cloudclinic.notification.domain.NotificationSeverity;
import com.neusoft.cloudclinic.notification.domain.NotificationStatus;
import com.neusoft.cloudclinic.notification.dto.CursorPullResponse;
import com.neusoft.cloudclinic.notification.dto.NotificationResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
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

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
@ContextConfiguration(classes = {
        NotificationController.class,
        NotificationControllerTest.CurrentUserResolverConfig.class
})
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationApplicationService notificationApplicationService;

    @Test
    void latestBindsCurrentUserAndIgnoresClientAccountIdQuery() throws Exception {
        when(notificationApplicationService.latestForCurrentAccount(CurrentUserResolverConfig.TEST_USER, 20))
                .thenReturn(List.of(notification(42L)));

        mockMvc.perform(get("/api/notifications?accountId=999&size=20")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].notificationId").value(42));

        verify(notificationApplicationService).latestForCurrentAccount(CurrentUserResolverConfig.TEST_USER, 20);
        verify(notificationApplicationService, never()).latest(eq(999L), eq(20));
    }

    @Test
    void pullBindsCurrentUserCursorAndSize() throws Exception {
        when(notificationApplicationService.pullForCurrentAccount(CurrentUserResolverConfig.TEST_USER, 41L, 10))
                .thenReturn(new CursorPullResponse(42L, false, List.of(notification(42L))));

        mockMvc.perform(get("/api/notifications/pull?accountId=999&afterCursor=41&size=10")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nextCursor").value(42));

        verify(notificationApplicationService).pullForCurrentAccount(CurrentUserResolverConfig.TEST_USER, 41L, 10);
    }

    @Test
    void markReadBindsCurrentUserAndBody() throws Exception {
        when(notificationApplicationService.markReadForCurrentAccount(CurrentUserResolverConfig.TEST_USER,
                List.of(42L, 43L), "notification-read-key-1"))
                .thenReturn(List.of(notification(42L), notification(43L)));

        mockMvc.perform(patch("/api/notifications/read?accountId=999")
                        .header("Authorization", CurrentUserResolverConfig.USER_TOKEN)
                        .header("Idempotency-Key", "notification-read-key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"notificationIds\":[42,43]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].notificationId").value(42));

        verify(notificationApplicationService).markReadForCurrentAccount(CurrentUserResolverConfig.TEST_USER,
                List.of(42L, 43L), "notification-read-key-1");
        verify(notificationApplicationService, never()).markRead(eq(999L), eq(List.of(42L, 43L)));
    }

    private NotificationResponse notification(Long id) {
        LocalDateTime now = LocalDateTime.now();
        return new NotificationResponse(id, id, "title", "content", NotificationSeverity.INFO,
                NotificationStatus.UNREAD, "PAYMENT", "99", "user:7", List.of("user:7"), null, now, 0L);
    }

    @TestConfiguration
    static class CurrentUserResolverConfig implements WebMvcConfigurer {
        static final String USER_TOKEN = "Bearer user-token";
        static final CurrentUserInfo TEST_USER = new CurrentUserInfo(
                7L, "PATIENT", Set.of("PATIENT"), 70L, null, null, null, "default", 0L, 0L);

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
                    if (request != null && USER_TOKEN.equals(request.getHeader("Authorization"))) {
                        return TEST_USER;
                    }
                    return null;
                }
            });
        }
    }
}
