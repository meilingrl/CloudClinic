package com.neusoft.cloudclinic.common.domain;

public enum InboxStatus {
    RECEIVED,
    PROCESSING,
    PROCESSED,
    RETRYING,
    SKIPPED_OLD_VERSION,
    FAILED,
    DEAD_LETTERED
}
