package com.neusoft.cloudclinic.common.security;

import java.util.Set;

public class CurrentUserInfo {

    private Long accountId;
    private String activeRole;
    private Set<String> roles;
    private Long patientId;
    private Long staffId;
    private Long departmentId;
    private Long profileId;
    private String tenant;
    private long permissionsVersion;
    private long tokenVersion;

    public CurrentUserInfo(Long accountId, String activeRole, Set<String> roles, Long patientId,
            Long staffId, Long departmentId, Long profileId, String tenant,
            long permissionsVersion, long tokenVersion) {
        this.accountId = accountId;
        this.activeRole = activeRole;
        this.roles = roles;
        this.patientId = patientId;
        this.staffId = staffId;
        this.departmentId = departmentId;
        this.profileId = profileId;
        this.tenant = tenant;
        this.permissionsVersion = permissionsVersion;
        this.tokenVersion = tokenVersion;
    }

    public Long getAccountId() {
        return accountId;
    }

    public String getActiveRole() {
        return activeRole;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getStaffId() {
        return staffId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public Long getProfileId() {
        return profileId;
    }

    public String getTenant() {
        return tenant;
    }

    public long getPermissionsVersion() {
        return permissionsVersion;
    }

    public long getTokenVersion() {
        return tokenVersion;
    }
}
