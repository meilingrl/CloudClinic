package com.neusoft.cloudclinic.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.neusoft.cloudclinic.common.security.CurrentUserInfo;
import com.neusoft.cloudclinic.common.security.CurrentUserHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;
import java.util.Set;

class JpaAutoConfigurationTest {

    private final JpaAutoConfiguration configuration = new JpaAutoConfiguration();

    @BeforeEach
    @AfterEach
    void clearContextHolder() {
        CurrentUserHolder.clear();
    }

    @Nested
    @DisplayName("正常路径：auditorAware Bean 行为契约")
    class AuditorAwareBean {

        @Test
        @DisplayName("Bean 创建成功，返回非 null AuditorAware")
        void beanCreated() {
            AuditorAware<String> auditorAware = configuration.auditorAware();
            assertThat(auditorAware).isNotNull();
        }

        @Test
        @DisplayName("auditorAware() 返回的 AuditorAware 行为一致")
        void auditorAwareBehaviorIsConsistent() {
            AuditorAware<String> first = configuration.auditorAware();
            AuditorAware<String> second = configuration.auditorAware();
            assertThat(first.getCurrentAuditor()).isEqualTo(second.getCurrentAuditor());
        }
    }

    @Nested
    @DisplayName("正常路径：CurrentUserHolder 有用户时行为契约")
    class WithCurrentUser {

        @Test
        @DisplayName("返回用户 accountId 的字符串形式")
        void returnsCurrentUserAccountId() {
            CurrentUserInfo userInfo = new CurrentUserInfo(42L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserHolder.set(userInfo);

            AuditorAware<String> auditorAware = configuration.auditorAware();
            Optional<String> current = auditorAware.getCurrentAuditor();

            assertThat(current).isPresent();
            assertThat(current.get()).isEqualTo("42");
        }

        @Test
        @DisplayName("不同 accountId 返回不同字符串")
        void differentAccountIdsReturnDifferentStrings() {
            CurrentUserInfo user1 = new CurrentUserInfo(1L, "ADMIN", Set.of("ADMIN"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserHolder.set(user1);
            AuditorAware<String> auditorAware = configuration.auditorAware();
            assertThat(auditorAware.getCurrentAuditor()).contains("1");

            CurrentUserInfo user2 = new CurrentUserInfo(999L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserHolder.set(user2);
            assertThat(auditorAware.getCurrentAuditor()).contains("999");
        }
    }

    @Nested
    @DisplayName("边界条件：CurrentUserHolder 无用户时行为契约")
    class WithoutCurrentUser {

        @Test
        @DisplayName("CurrentUserHolder 无用户时，返回 system")
        void returnsSystemWhenNoUser() {
            CurrentUserHolder.clear();

            AuditorAware<String> auditorAware = configuration.auditorAware();
            Optional<String> current = auditorAware.getCurrentAuditor();

            assertThat(current).isPresent();
            assertThat(current.get()).isEqualTo("system");
        }

        @Test
        @DisplayName("CurrentUserHolder 用户 accountId 为 null 时，返回 system")
        void returnsSystemWhenAccountIdIsNull() {
            CurrentUserInfo userInfo = new CurrentUserInfo(null, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserHolder.set(userInfo);

            AuditorAware<String> auditorAware = configuration.auditorAware();
            Optional<String> current = auditorAware.getCurrentAuditor();

            assertThat(current).isPresent();
            assertThat(current.get()).isEqualTo("system");
        }
    }

    @Nested
    @DisplayName("状态交互：AuditorAware 不抛异常契约")
    class NoExceptionThrown {

        @Test
        @DisplayName("任何情况下 getCurrentAuditor 不抛异常，始终返回 Optional")
        void neverThrowsException() {
            CurrentUserHolder.clear();
            AuditorAware<String> auditorAware = configuration.auditorAware();
            Optional<String> result = auditorAware.getCurrentAuditor();
            assertThat(result).isPresent();
        }

        @Test
        @DisplayName("清除 CurrentUserHolder 后再次调用仍返回 system")
        void clearThenCallReturnsSystem() {
            CurrentUserInfo userInfo = new CurrentUserInfo(42L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserHolder.set(userInfo);
            AuditorAware<String> auditorAware = configuration.auditorAware();
            assertThat(auditorAware.getCurrentAuditor()).contains("42");

            CurrentUserHolder.clear();
            assertThat(auditorAware.getCurrentAuditor()).contains("system");
        }
    }
}
