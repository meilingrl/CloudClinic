package com.neusoft.cloudclinic.common.api;

import java.time.Instant;
import java.util.UUID;

public class Result<T> {

    private String code;
    private String message;
    private T data;
    private String traceId;
    private Instant timestamp;

    private Result(String code, String message, T data, String traceId) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.traceId = traceId;
        this.timestamp = Instant.now();
    }

    public static <T> Result<T> success(T data) {
        return success("操作成功", data);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>("SUCCESS", message, data, UUID.randomUUID().toString());
    }

    public static <T> Result<T> failure(String code, String message) {
        return failure(code, message, UUID.randomUUID().toString());
    }

    public static <T> Result<T> failure(String code, String message, String traceId) {
        return new Result<>(code, message, null, traceId);
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
