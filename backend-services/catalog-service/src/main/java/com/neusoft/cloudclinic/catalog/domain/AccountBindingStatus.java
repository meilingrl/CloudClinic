package com.neusoft.cloudclinic.catalog.domain;

public enum AccountBindingStatus {
    UNBOUND,
    BOUND,
    ACCOUNT_BIND_FAILED,
    AUTH_TIMEOUT_RETRYABLE,
    PERMISSION_SYNC_FAILED
}
