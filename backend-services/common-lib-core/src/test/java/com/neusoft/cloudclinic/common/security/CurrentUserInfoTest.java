package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CurrentUserInfoTest {

    @Nested
    @DisplayName("全参构造行为契约")
    class AllArgsConstructor {

        @Test
        @DisplayName("正常路径：所有字段通过构造赋值")
        void allFieldsAssigned() {
            CurrentUserInfo info = new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR", "ADMIN"),
                    10L, 20L, 30L, 40L, "tenant1", 5L, 3L);
            assertThat(info.getAccountId()).isEqualTo(1L);
            assertThat(info.getActiveRole()).isEqualTo("DOCTOR");
            assertThat(info.getRoles()).containsExactlyInAnyOrder("DOCTOR", "ADMIN");
            assertThat(info.getPatientId()).isEqualTo(10L);
            assertThat(info.getStaffId()).isEqualTo(20L);
            assertThat(info.getDepartmentId()).isEqualTo(30L);
            assertThat(info.getProfileId()).isEqualTo(40L);
            assertThat(info.getTenant()).isEqualTo("tenant1");
            assertThat(info.getPermissionsVersion()).isEqualTo(5L);
            assertThat(info.getTokenVersion()).isEqualTo(3L);
        }

        @Test
        @DisplayName("边界条件：nullable 字段为 null")
        void nullableFieldsAsNull() {
            CurrentUserInfo info = new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            assertThat(info.getPatientId()).isNull();
            assertThat(info.getStaffId()).isNull();
            assertThat(info.getDepartmentId()).isNull();
            assertThat(info.getProfileId()).isNull();
        }

        @Test
        @DisplayName("边界条件：空 roles 集合")
        void emptyRoles() {
            CurrentUserInfo info = new CurrentUserInfo(1L, "DOCTOR", Set.of(),
                    null, null, null, null, "t1", 1L, 0L);
            assertThat(info.getRoles()).isEmpty();
        }

        @Test
        @DisplayName("边界条件：accountId 为 0")
        void zeroAccountId() {
            CurrentUserInfo info = new CurrentUserInfo(0L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 0L, 0L);
            assertThat(info.getAccountId()).isEqualTo(0L);
        }
    }
}
