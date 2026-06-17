package com.neusoft.cloudclinic.auth.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PermissionDefinitionTest {

    @Test
    void enabledFlagAndEnumFields() {
        PermissionDefinition permission = new PermissionDefinition();
        permission.setPermissionCode("auth.permissions");
        permission.setPermissionName("权限查询");
        permission.setPermissionType(PermissionType.OPERATION);
        permission.setEnabled(true);

        assertThat(permission.isEnabled()).isTrue();
        assertThat(permission.getPermissionType()).isEqualTo(PermissionType.OPERATION);

        permission.setEnabled(false);
        assertThat(permission.isEnabled()).isFalse();
    }
}
