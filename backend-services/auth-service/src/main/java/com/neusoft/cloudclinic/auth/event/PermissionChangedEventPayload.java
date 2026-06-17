package com.neusoft.cloudclinic.auth.event;

import java.util.Set;

public class PermissionChangedEventPayload {

    private Long accountId;
    private Set<String> affectedRoles;
    private long oldPermissionsVersion;
    private long newPermissionsVersion;
    private String reason;

    public PermissionChangedEventPayload() {
    }

    public PermissionChangedEventPayload(Long accountId, Set<String> affectedRoles,
            long oldPermissionsVersion, long newPermissionsVersion, String reason) {
        this.accountId = accountId;
        this.affectedRoles = affectedRoles;
        this.oldPermissionsVersion = oldPermissionsVersion;
        this.newPermissionsVersion = newPermissionsVersion;
        this.reason = reason;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public Set<String> getAffectedRoles() {
        return affectedRoles;
    }

    public void setAffectedRoles(Set<String> affectedRoles) {
        this.affectedRoles = affectedRoles;
    }

    public long getOldPermissionsVersion() {
        return oldPermissionsVersion;
    }

    public void setOldPermissionsVersion(long oldPermissionsVersion) {
        this.oldPermissionsVersion = oldPermissionsVersion;
    }

    public long getNewPermissionsVersion() {
        return newPermissionsVersion;
    }

    public void setNewPermissionsVersion(long newPermissionsVersion) {
        this.newPermissionsVersion = newPermissionsVersion;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
