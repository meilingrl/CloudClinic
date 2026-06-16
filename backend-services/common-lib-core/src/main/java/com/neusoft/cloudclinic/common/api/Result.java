package com.neusoft.cloudclinic.common.api;

import java.time.Instant;
import java.util.UUID;

public class Result<T> {

    private String code;
    private String message;
    private T data;
    private String traceId;
    private Instant timestamp;
    private ErrorDetail error;

    private Result(String code, String message, T data, String traceId, ErrorDetail error) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.traceId = traceId;
        this.timestamp = Instant.now();
        this.error = error;
    }

    public static <T> Result<T> success(T data) {
        return success("操作成功", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>("SUCCESS", message, data, UUID.randomUUID().toString(), null);
    }

    public static <T> Result<T> failure(ErrorCode errorCode) {
        return new Result<>(errorCode.code(), errorCode.message(), null, UUID.randomUUID().toString(), null);
    }

    public static <T> Result<T> failure(ErrorCode errorCode, String message) {
        return new Result<>(errorCode.code(), message, null, UUID.randomUUID().toString(), null);
    }

    public static <T> Result<T> failureWithDetail(ErrorCode errorCode, String message, ErrorDetail errorDetail) {
        return new Result<>(errorCode.code(), message, null, UUID.randomUUID().toString(), errorDetail);
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public String getTraceId() {
        return traceId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public ErrorDetail getError() {
        return error;
    }
}
