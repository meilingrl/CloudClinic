package com.neusoft.cloudclinic.common.exception;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.api.ErrorDetail;

public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String detailMessage;
    private final ErrorDetail errorDetail;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.message());
        this.errorCode = errorCode;
        this.detailMessage = errorCode.message();
        this.errorDetail = null;
    }

    public BusinessException(ErrorCode errorCode, String detailMessage) {
        super(detailMessage);
        this.errorCode = errorCode;
        this.detailMessage = detailMessage;
        this.errorDetail = null;
    }

    public BusinessException(ErrorCode errorCode, String detailMessage, ErrorDetail errorDetail) {
        super(detailMessage);
        this.errorCode = errorCode;
        this.detailMessage = detailMessage;
        this.errorDetail = errorDetail;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getDetailMessage() {
        return detailMessage;
    }

    public ErrorDetail getErrorDetail() {
        return errorDetail;
    }
}
