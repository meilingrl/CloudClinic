package com.neusoft.cloudclinic.auth.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RoleDefinitionTest {

    @Test
    void enabledFlagAndEnumFields() {
        RoleDefinition role = new RoleDefinition();
        role.setRoleCode("ADMIN");
        role.setRoleName("管理员");
        role.setRoleType(RoleType.SYSTEM);
        role.setEnabled(true);

        assertThat(role.isEnabled()).isTrue();
        assertThat(role.getRoleType()).isEqualTo(RoleType.SYSTEM);

        role.setEnabled(false);
        assertThat(role.isEnabled()).isFalse();
    }
}
