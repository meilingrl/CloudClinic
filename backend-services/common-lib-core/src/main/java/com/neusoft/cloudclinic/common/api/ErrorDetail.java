package com.neusoft.cloudclinic.common.api;

public class ErrorDetail {

    private String service;
    private String stage;
    private String reason;
    private boolean retryable;
    private String requiredAction;

    private ErrorDetail(String service, String stage, String reason, boolean retryable, String requiredAction) {
        this.service = service;
        this.stage = stage;
        this.reason = reason;
        this.retryable = retryable;
        this.requiredAction = requiredAction;
    }

    public static ErrorDetail of(String service, String stage, String reason, boolean retryable, String requiredAction) {
        return new ErrorDetail(service, stage, reason, retryable, requiredAction);
    }

    public String getService() {
        return service;
    }

    public String getStage() {
        return stage;
    }

    public String getReason() {
        return reason;
    }

    public boolean isRetryable() {
        return retryable;
    }

    public String getRequiredAction() {
        return requiredAction;
    }
}
