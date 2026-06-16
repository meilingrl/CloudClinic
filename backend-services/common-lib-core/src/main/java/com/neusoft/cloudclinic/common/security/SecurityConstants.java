package com.neusoft.cloudclinic.common.security;

public final class SecurityConstants {

    private SecurityConstants() {}

    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String X_ACCOUNT_ID = "X-Account-Id";
    public static final String X_ACTIVE_ROLE = "X-Active-Role";
    public static final String X_TENANT = "X-Tenant";
    public static final String X_PERMISSIONS_VERSION = "X-Permissions-Version";
    public static final String X_TRACE_ID = "X-Trace-Id";
    public static final String X_CALLER_SERVICE = "X-Caller-Service";
    public static final String X_SERVICE_SCOPE = "X-Service-Scope";
    public static final int BEARER_PREFIX_LENGTH = 7;
}
