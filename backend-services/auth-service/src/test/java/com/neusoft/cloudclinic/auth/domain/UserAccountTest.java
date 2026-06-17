package com.neusoft.cloudclinic.auth.domain;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserAccountTest {

    @Test
    void activeStatusAndVersionTransitions() {
        UserAccount account = new UserAccount();
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setTokenVersion(0L);
        account.setPermissionsVersion(0L);

        assertThat(account.isActive()).isTrue();
        assertThat(account.increaseTokenVersion()).isEqualTo(1L);
        assertThat(account.increasePermissionsVersion()).isEqualTo(1L);

        account.disable();
        assertThat(account.getAccountStatus()).isEqualTo(AccountStatus.DISABLED);
        account.lock();
        assertThat(account.getAccountStatus()).isEqualTo(AccountStatus.LOCKED);
        account.activate();
        assertThat(account.getAccountStatus()).isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    void switchDefaultRoleRequiresBoundRole() {
        UserAccount account = new UserAccount();
        account.setRoles(Set.of("DOCTOR"));

        account.switchDefaultRole("DOCTOR");
        assertThat(account.getDefaultRole()).isEqualTo("DOCTOR");

        assertThatThrownBy(() -> account.switchDefaultRole("ADMIN"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.FORBIDDEN);
    }
}
