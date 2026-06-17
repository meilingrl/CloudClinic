package com.neusoft.cloudclinic.auth.dto;

import java.util.List;

public class PermissionResponse {

    private String activeRole;
    private List<String> permissions;
    private long permissionsVersion;

    public String getActiveRole() {
        return activeRole;
    }

    public void setActiveRole(String activeRole) {
        this.activeRole = activeRole;
    }

    public List<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<String> permissions) {
        this.permissions = permissions;
    }

    public long getPermissionsVersion() {
        return permissionsVersion;
    }

    public void setPermissionsVersion(long permissionsVersion) {
        this.permissionsVersion = permissionsVersion;
    }
}
