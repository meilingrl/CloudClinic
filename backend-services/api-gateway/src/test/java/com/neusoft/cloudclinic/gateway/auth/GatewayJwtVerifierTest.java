package com.neusoft.cloudclinic.gateway.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.JwtProperties;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import java.time.Instant;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GatewayJwtVerifierTest {

    @Test
    @DisplayName("有效 JWT 映射为网关 claims 快照")
    void validTokenMapsToGatewayClaims() {
        GatewayJwtVerifier verifier = new GatewayJwtVerifier(jwtTokenProvider(1800L));
        Instant beforeVerify = Instant.now();
        String token = jwtTokenProvider(1800L).generateAccessToken(12L, "DOCTOR", Set.of("DOCTOR", "ADMIN"),
                21L, 31L, 41L, 51L, "tenant-a", 7L, 2L);

        GatewayJwtClaims claims = verifier.verify(token);

        assertThat(claims.accountId()).isEqualTo(12L);
        assertThat(claims.activeRole()).isEqualTo("DOCTOR");
        assertThat(claims.roles()).containsExactlyInAnyOrder("DOCTOR", "ADMIN");
        assertThat(claims.patientId()).isEqualTo(21L);
        assertThat(claims.staffId()).isEqualTo(31L);
        assertThat(claims.departmentId()).isEqualTo(41L);
        assertThat(claims.profileId()).isEqualTo(51L);
        assertThat(claims.tenant()).isEqualTo("tenant-a");
        assertThat(claims.permissionsVersion()).isEqualTo(7L);
        assertThat(claims.tokenVersion()).isEqualTo(2L);
        assertThat(claims.expiresAt()).isAfter(beforeVerify);
    }

    @Test
    @DisplayName("缺少必需 claims 返回 AUTH_REQUIRED")
    void missingRequiredClaimsReturnsAuthRequired() {
        JwtTokenProvider tokenProvider = jwtTokenProvider(1800L);
        GatewayJwtVerifier verifier = new GatewayJwtVerifier(tokenProvider);
        String token = tokenProvider.generateAccessToken(12L, " ", Set.of("DOCTOR"),
                null, null, null, null, "tenant-a", 1L, 1L);

        assertThatThrownBy(() -> verifier.verify(token))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.AUTH_REQUIRED));
    }

    @Test
    @DisplayName("过期 JWT 返回 TOKEN_EXPIRED")
    void expiredTokenReturnsTokenExpired() {
        JwtTokenProvider tokenProvider = jwtTokenProvider(-1L);
        GatewayJwtVerifier verifier = new GatewayJwtVerifier(tokenProvider);
        String token = tokenProvider.generateAccessToken(12L, "DOCTOR", Set.of("DOCTOR"),
                null, null, null, null, "tenant-a", 1L, 1L);

        assertThatThrownBy(() -> verifier.verify(token))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.TOKEN_EXPIRED));
    }

    @Test
    @DisplayName("非法 JWT 返回 AUTH_REQUIRED")
    void invalidTokenReturnsAuthRequired() {
        GatewayJwtVerifier verifier = new GatewayJwtVerifier(jwtTokenProvider(1800L));

        assertThatThrownBy(() -> verifier.verify("not-a-jwt"))
                .isInstanceOfSatisfying(BusinessException.class,
                        ex -> assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.AUTH_REQUIRED));
    }

    private JwtTokenProvider jwtTokenProvider(long ttlSeconds) {
        JwtProperties properties = new JwtProperties();
        properties.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
        properties.setIssuer("cloudclinic");
        properties.setAccessTokenTtlSeconds(ttlSeconds);
        return new JwtTokenProvider(properties);
    }
}
