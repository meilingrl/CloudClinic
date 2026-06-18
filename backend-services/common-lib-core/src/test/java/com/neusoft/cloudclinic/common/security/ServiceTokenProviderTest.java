package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ServiceTokenProviderTest {

    private ServiceTokenProvider provider;
    private ServiceTokenProperties properties;

    @BeforeEach
    void setUp() {
        properties = new ServiceTokenProperties();
        properties.setSecret("default-dev-service-token-secret-key-at-least-256-bits-long");
        properties.setTtlSeconds(300L);
        properties.setAllowedClockSkewSeconds(30L);
        properties.setIssuer("cloudclinic");
        provider = new ServiceTokenProvider(properties);
    }

    @Nested
    @DisplayName("generateToken 行为契约")
    class GenerateToken {

        @Test
        @DisplayName("正常路径：签发 token 返回非空字符串")
        void returnsNonNullToken() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            assertThat(token).isNotNull().isNotBlank();
        }

        @Test
        @DisplayName("正常路径：签发的 token 可被同一实例 parseAndValidate 解析")
        void generatedTokenCanBeValidatedBySameInstance() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Jws<Claims> jws = provider.parseAndValidate(token, "patient-service");
            assertThat(jws.getPayload().getSubject()).isEqualTo("auth-service");
        }

        @Test
        @DisplayName("正常路径：iss 为 serviceTokenProperties.issuer")
        void issuerMatchesProperties() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            assertThat(claims.getIssuer()).isEqualTo("cloudclinic");
        }

        @Test
        @DisplayName("正常路径：sub 为 callerService")
        void subjectIsCallerService() {
            String token = provider.generateToken("gateway", "order-service",
                    "order.create", "trace-456", "tenant2");
            Claims claims = provider.parseClaims(token);
            assertThat(claims.getSubject()).isEqualTo("gateway");
        }

        @Test
        @DisplayName("正常路径：aud 为 targetService")
        void audienceIsTargetService() {
            String token = provider.generateToken("gateway", "order-service",
                    "order.create", "trace-456", "tenant2");
            Claims claims = provider.parseClaims(token);
            assertThat(claims.getAudience()).contains("order-service");
        }

        @Test
        @DisplayName("正常路径：scope、traceId、tenant 存入 claims")
        void customClaimsPresent() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            assertThat(claims.get("scope", String.class)).isEqualTo("patient.read");
            assertThat(claims.get("traceId", String.class)).isEqualTo("trace-123");
            assertThat(claims.get("tenant", String.class)).isEqualTo("tenant1");
        }

        @Test
        @DisplayName("正常路径：iat 和 exp 时间差等于 ttlSeconds")
        void expirationMatchesTtl() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            long ttlSeconds = (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / 1000;
            assertThat(ttlSeconds).isEqualTo(300L);
        }
    }

    @Nested
    @DisplayName("parseAndValidate 行为契约")
    class ParseAndValidate {

        @Test
        @DisplayName("正常路径：audience 匹配时返回 Jws")
        void succeedsForCorrectAudience() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Jws<Claims> jws = provider.parseAndValidate(token, "patient-service");
            assertThat(jws.getPayload().getSubject()).isEqualTo("auth-service");
        }

        @Test
        @DisplayName("错误路径：audience 不匹配抛 BusinessException(SERVICE_AUTH_REQUIRED)")
        void throwsForWrongAudience() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            assertThatThrownBy(() -> provider.parseAndValidate(token, "other-service"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_AUTH_REQUIRED));
        }

        @Test
        @DisplayName("错误路径：无效 token 抛 BusinessException(SERVICE_AUTH_REQUIRED)")
        void throwsForInvalidToken() {
            assertThatThrownBy(() -> provider.parseAndValidate("invalid.token", "patient-service"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_AUTH_REQUIRED));
        }

        @Test
        @DisplayName("错误路径：签名错误抛 BusinessException(SERVICE_AUTH_REQUIRED)")
        void throwsForWrongSignature() {
            ServiceTokenProperties otherProps = new ServiceTokenProperties();
            otherProps.setSecret("another-dev-service-token-secret-key-at-least-256-bits-long");
            otherProps.setIssuer("cloudclinic");
            ServiceTokenProvider otherProvider = new ServiceTokenProvider(otherProps);

            String token = otherProvider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            assertThatThrownBy(() -> provider.parseAndValidate(token, "patient-service"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_AUTH_REQUIRED));
        }

        @Test
        @DisplayName("错误路径：过期 token 抛 BusinessException(SERVICE_TOKEN_EXPIRED)")
        void throwsForExpiredToken() throws InterruptedException {
            ServiceTokenProperties shortLivedProps = new ServiceTokenProperties();
            shortLivedProps.setSecret("default-dev-service-token-secret-key-at-least-256-bits-long");
            shortLivedProps.setTtlSeconds(1L);
            shortLivedProps.setAllowedClockSkewSeconds(0L);
            shortLivedProps.setIssuer("cloudclinic");
            ServiceTokenProvider shortLivedProvider = new ServiceTokenProvider(shortLivedProps);

            String token = shortLivedProvider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Thread.sleep(1500);

            assertThatThrownBy(() -> shortLivedProvider.parseAndValidate(token, "patient-service"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_TOKEN_EXPIRED));
        }
    }

    @Nested
    @DisplayName("validateScope 行为契约")
    class ValidateScope {

        @Test
        @DisplayName("正常路径：scope 精确匹配通过")
        void passesForExactMatch() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            assertThatCode(() -> provider.validateScope(claims, "patient.read"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("正常路径：scope 通配前缀匹配通过")
        void passesForWildcardPrefix() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.*", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            assertThatCode(() -> provider.validateScope(claims, "patient.read"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("正常路径：通配匹配多级 scope")
        void wildcardMatchesNestedScope() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.*", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            assertThatCode(() -> provider.validateScope(claims, "patient.profile.update"))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("错误路径：scope 不匹配抛 BusinessException(SERVICE_SCOPE_DENIED)")
        void throwsForMismatch() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "order.read", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            assertThatThrownBy(() -> provider.validateScope(claims, "patient.read"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_SCOPE_DENIED));
        }

        @Test
        @DisplayName("错误路径：通配前缀不匹配抛 BusinessException(SERVICE_SCOPE_DENIED)")
        void throwsForNonMatchingWildcard() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "order.*", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            assertThatThrownBy(() -> provider.validateScope(claims, "patient.read"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_SCOPE_DENIED));
        }

        @Test
        @DisplayName("边界条件：scope 为 null 时抛 BusinessException(SERVICE_SCOPE_DENIED)")
        void throwsForNullScope() {
            ServiceTokenProperties props = new ServiceTokenProperties();
            props.setSecret("default-dev-service-token-secret-key-at-least-256-bits-long");
            props.setIssuer("cloudclinic");
            ServiceTokenProvider p = new ServiceTokenProvider(props);
            Claims claims = io.jsonwebtoken.Jwts.claims().build();
            assertThatThrownBy(() -> p.validateScope(claims, "patient.read"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_SCOPE_DENIED));
        }

        @Test
        @DisplayName("边界条件：requiredScope 为空字符串且 scope 不匹配时抛 BusinessException(SERVICE_SCOPE_DENIED)")
        void throwsForEmptyRequiredScope() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            assertThatThrownBy(() -> provider.validateScope(claims, ""))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_SCOPE_DENIED));
        }
    }

    @Nested
    @DisplayName("parseClaims 行为契约")
    class ParseClaims {

        @Test
        @DisplayName("正常路径：返回 claims body")
        void returnsClaimsBody() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);
            assertThat(claims).isNotNull();
            assertThat(claims.getSubject()).isEqualTo("auth-service");
        }
    }

    @Nested
    @DisplayName("构造前置条件行为契约")
    class ConstructorPrecondition {

        @Test
        @DisplayName("密钥不满足 HMAC-SHA256 长度要求时抛 IllegalStateException")
        void throwsForShortSecret() {
            ServiceTokenProperties props = new ServiceTokenProperties();
            props.setSecret("short");
            assertThatThrownBy(() -> new ServiceTokenProvider(props))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("null 密钥时抛 IllegalStateException")
        void throwsForNullSecret() {
            ServiceTokenProperties props = new ServiceTokenProperties();
            props.setSecret(null);
            assertThatThrownBy(() -> new ServiceTokenProvider(props))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("合法密钥构造成功")
        void succeedsForValidSecret() {
            ServiceTokenProperties props = new ServiceTokenProperties();
            props.setSecret("default-dev-service-token-secret-key-at-least-256-bits-long");
            ServiceTokenProvider p = new ServiceTokenProvider(props);
            assertThat(p).isNotNull();
        }
    }

    @Nested
    @DisplayName("ServiceTokenProperties 默认值行为契约")
    class ServiceTokenPropertiesDefaults {

        @Test
        @DisplayName("ttlSeconds 默认值为 300")
        void ttlSecondsDefault() {
            ServiceTokenProperties props = new ServiceTokenProperties();
            assertThat(props.getTtlSeconds()).isEqualTo(300L);
        }

        @Test
        @DisplayName("allowedClockSkewSeconds 默认值为 30")
        void allowedClockSkewSecondsDefault() {
            ServiceTokenProperties props = new ServiceTokenProperties();
            assertThat(props.getAllowedClockSkewSeconds()).isEqualTo(30L);
        }

        @Test
        @DisplayName("issuer 默认值为 cloudclinic")
        void issuerDefault() {
            ServiceTokenProperties props = new ServiceTokenProperties();
            assertThat(props.getIssuer()).isEqualTo("cloudclinic");
        }
    }

    @Nested
    @DisplayName("validateTraceId 行为契约")
    class ValidateTraceId {

        @Test
        @DisplayName("正常路径：token traceId 与请求头 X-Trace-Id 一致时通过")
        void passesForMatchingTraceId() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);

            assertThatCode(() -> provider.validateTraceId(claims, " trace-123 "))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("错误路径：请求头 traceId 缺失抛 SERVICE_AUTH_REQUIRED")
        void throwsForMissingHeaderTraceId() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-123", "tenant1");
            Claims claims = provider.parseClaims(token);

            assertThatThrownBy(() -> provider.validateTraceId(claims, null))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_AUTH_REQUIRED));
        }

        @Test
        @DisplayName("错误路径：token traceId 与请求头 X-Trace-Id 不一致抛 SERVICE_AUTH_REQUIRED")
        void throwsForMismatchedTraceId() {
            String token = provider.generateToken("auth-service", "patient-service",
                    "patient.read", "trace-token", "tenant1");
            Claims claims = provider.parseClaims(token);

            assertThatThrownBy(() -> provider.validateTraceId(claims, "trace-header"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                            .isEqualTo(ErrorCode.SERVICE_AUTH_REQUIRED));
        }
    }
}
