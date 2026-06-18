package com.neusoft.cloudclinic.common.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.domain.IdempotencyRecord;
import com.neusoft.cloudclinic.common.domain.IdempotencyStatus;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.repository.IdempotencyRecordRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

@Service
public class IdempotencyService {

    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final ObjectMapper objectMapper;

    public IdempotencyService(IdempotencyRecordRepository idempotencyRecordRepository, ObjectMapper objectMapper) {
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.objectMapper = objectMapper;
    }

    public <T> T execute(String idempotencyKey, String action, String businessKey, Object request,
            Class<T> responseType, Supplier<T> supplier) {
        String key = requireKey(idempotencyKey);
        String requestHash = requestHash(action, businessKey, request);
        return idempotencyRecordRepository.findByIdempotencyKey(key)
                .map(existing -> replayOrReject(existing, requestHash, responseType))
                .orElseGet(() -> executeNew(key, action, businessKey, requestHash, responseType, supplier));
    }

    private <T> T executeNew(String key, String action, String businessKey, String requestHash,
            Class<T> responseType, Supplier<T> supplier) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.setIdempotencyKey(key);
        record.setAction(action);
        record.setBusinessKey(businessKey);
        record.setRequestHash(requestHash);
        record.setStatus(IdempotencyStatus.PROCESSING);
        record.setExpiresAt(LocalDateTime.now().plusDays(7));
        idempotencyRecordRepository.save(record);

        T response = supplier.get();
        record.setResponseSnapshot(write(response));
        record.setStatus(IdempotencyStatus.COMPLETED);
        idempotencyRecordRepository.save(record);
        return response;
    }

    private <T> T replayOrReject(IdempotencyRecord existing, String requestHash, Class<T> responseType) {
        if (!requestHash.equals(existing.getRequestHash())) {
            throw new BusinessException(ErrorCode.IDEMPOTENCY_REPLAY, "idempotency key conflicts with previous request");
        }
        if (existing.getStatus() != IdempotencyStatus.COMPLETED || existing.getResponseSnapshot() == null) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT, "idempotent request is still processing");
        }
        try {
            return objectMapper.readValue(existing.getResponseSnapshot(), responseType);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to restore idempotent response");
        }
    }

    private String requireKey(String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "Idempotency-Key is required");
        }
        if (idempotencyKey.length() > 128) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "Idempotency-Key is too long");
        }
        return idempotencyKey.trim();
    }

    private String requestHash(String action, String businessKey, Object request) {
        Map<String, Object> canonical = new LinkedHashMap<>();
        canonical.put("action", action);
        canonical.put("businessKey", businessKey);
        canonical.put("request", request);
        return sha256(write(canonical));
    }

    private String write(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize idempotency payload");
        }
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "SHA-256 is unavailable");
        }
    }
}
