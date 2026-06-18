package com.neusoft.cloudclinic.medicalrecord.security;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.ServiceTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import org.springframework.stereotype.Service;

@Service
public class ServiceTokenGuard {

    private static final String BEARER_PREFIX = "Bearer ";
    private final ServiceTokenProvider serviceTokenProvider;

    public ServiceTokenGuard(ServiceTokenProvider serviceTokenProvider) {
        this.serviceTokenProvider = serviceTokenProvider;
    }

    public Claims requireScope(String authorization, String requiredScope, String traceId) {
        if (authorization == null || authorization.isBlank() || !authorization.startsWith(BEARER_PREFIX)) {
            throw new BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED);
        }
        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (token.isBlank()) {
            throw new BusinessException(ErrorCode.SERVICE_AUTH_REQUIRED);
        }
        Jws<Claims> jws = serviceTokenProvider.parseAndValidate(token, "medical-record-service");
        serviceTokenProvider.validateScope(jws.getPayload(), requiredScope);
        serviceTokenProvider.validateTraceId(jws.getPayload(), traceId);
        return jws.getPayload();
    }
}
