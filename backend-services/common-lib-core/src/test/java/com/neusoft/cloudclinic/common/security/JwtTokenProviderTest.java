package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JwtTokenProviderTest {

    private JwtTokenProvider provider;
    private JwtProperties jwtProperties;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
        jwtProperties.setAccessTokenTtlSeconds(1800L);
        jwtProperties.setIssuer("cloudclinic");
        provider = new JwtTokenProvider(jwtProperties);
    }

    @Nested
    @DisplayName("generateAccessToken 行为契约")
    class GenerateAccessToken {

        @Test
        @DisplayName("正常路径：签发 token 返回非空字符串")
        void returnsNonNullToken() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR", "ADMIN"),
                    null, 100L, 200L, null, "tenant1", 1L, 0L);
            assertThat(token).isNotNull().isNotBlank();
        }

        @Test
        @DisplayName("正常路径：签发的 token 可被同一实例 parseToken 完整解析")
        void generatedTokenCanBeParsedBySameInstance() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    10L, 100L, 200L, 300L, "tenant1", 1L, 0L);
            Jws<Claims> jws = provider.parseToken(token);
            assertThat(jws.getPayload().getIssuer()).isEqualTo("cloudclinic");
        }

        @Test
        @DisplayName("正常路径：claims 中 iss 为 jwtProperties.issuer")
        void issuerMatchesProperties() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            Claims claims = provider.parseClaims(token);
            assertThat(claims.getIssuer()).isEqualTo("cloudclinic");
        }

        @Test
        @DisplayName("正常路径：claims 中 iat 和 exp 时间差等于 accessTokenTtlSeconds")
        void expirationMatchesTtl() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            Claims claims = provider.parseClaims(token);
            long ttlSeconds = (claims.getExpiration().getTime() - claims.getIssuedAt().getTime()) / 1000;
            assertThat(ttlSeconds).isEqualTo(1800L);
        }

        @Test
        @DisplayName("正常路径：claims 中包含 expiresAt 业务字段")
        void includesExpiresAtClaim() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            Claims claims = provider.parseClaims(token);
            String expiresAt = claims.get("expiresAt", String.class);
            assertThat(expiresAt).isNotBlank();
            assertThat(provider.getExpiresAt(claims)).isEqualTo(Instant.parse(expiresAt));
        }

        @Test
        @DisplayName("正常路径：nullable 字段为 null 时不放入 claims")
        void nullableFieldsOmittedWhenNull() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            Claims claims = provider.parseClaims(token);
            assertThat(claims.containsKey("patientId")).isFalse();
            assertThat(claims.containsKey("staffId")).isFalse();
            assertThat(claims.containsKey("departmentId")).isFalse();
            assertThat(claims.containsKey("profileId")).isFalse();
        }

        @Test
        @DisplayName("正常路径：nullable 字段非 null 时存在于 claims")
        void nullableFieldsPresentWhenNonNull() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    10L, 20L, 30L, 40L, "t1", 1L, 0L);
            Claims claims = provider.parseClaims(token);
            assertThat(claims.containsKey("patientId")).isTrue();
            assertThat(claims.containsKey("staffId")).isTrue();
            assertThat(claims.containsKey("departmentId")).isTrue();
            assertThat(claims.containsKey("profileId")).isTrue();
        }

        @Test
        @DisplayName("正常路径：roles 存为 JSON array")
        void rolesStoredAsArray() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR", "ADMIN"),
                    null, null, null, null, "t1", 1L, 0L);
            Claims claims = provider.parseClaims(token);
            Object roles = claims.get("roles");
            assertThat(roles).isInstanceOf(java.util.Collection.class);
        }

        @Test
        @DisplayName("边界条件：空 roles 集合")
        void emptyRolesSet() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of(),
                    null, null, null, null, "t1", 1L, 0L);
            Claims claims = provider.parseClaims(token);
            Set<String> roles = provider.getRoles(claims);
            assertThat(roles).isEmpty();
        }
    }

    @Nested
    @DisplayName("parseToken 行为契约")
    class ParseToken {

        @Test
        @DisplayName("正常路径：返回包含正确 claims 的 Jws")
        void returnsJwsWithCorrectClaims() {
            String token = provider.generateAccessToken(42L, "NURSE", Set.of("NURSE"),
                    null, null, null, null, "tenantX", 3L, 2L);
            Jws<Claims> jws = provider.parseToken(token);
            assertThat(provider.getAccountId(jws.getPayload())).isEqualTo(42L);
            assertThat(provider.getActiveRole(jws.getPayload())).isEqualTo("NURSE");
        }

        @Test
        @DisplayName("错误路径：签名无效抛 JwtException")
        void throwsJwtExceptionForInvalidSignature() {
            JwtProperties otherProps = new JwtProperties();
            otherProps.setSigningSecret("another-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
            otherProps.setIssuer("cloudclinic");
            JwtTokenProvider otherProvider = new JwtTokenProvider(otherProps);

            String token = otherProvider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            assertThatThrownBy(() -> provider.parseToken(token))
                    .isInstanceOf(JwtException.class);
        }

        @Test
        @DisplayName("错误路径：格式错误抛 JwtException")
        void throwsJwtExceptionForMalformedToken() {
            assertThatThrownBy(() -> provider.parseToken("not.a.valid-token"))
                    .isInstanceOf(JwtException.class);
        }

        @Test
        @DisplayName("错误路径：过期 token 抛 JwtException")
        void throwsJwtExceptionForExpiredToken() throws InterruptedException {
            JwtProperties shortLivedProps = new JwtProperties();
            shortLivedProps.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
            shortLivedProps.setAccessTokenTtlSeconds(1L);
            shortLivedProps.setIssuer("cloudclinic");
            JwtTokenProvider shortLivedProvider = new JwtTokenProvider(shortLivedProps);

            String token = shortLivedProvider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            Thread.sleep(1500);

            assertThatThrownBy(() -> shortLivedProvider.parseToken(token))
                    .isInstanceOf(JwtException.class);
        }
    }

    @Nested
    @DisplayName("parseClaims 行为契约")
    class ParseClaims {

        @Test
        @DisplayName("正常路径：返回 claims body")
        void returnsClaimsBody() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            Claims claims = provider.parseClaims(token);
            assertThat(claims).isNotNull();
            assertThat(claims.getIssuer()).isEqualTo("cloudclinic");
        }
    }

    @Nested
    @DisplayName("validateToken 行为契约")
    class ValidateToken {

        @Test
        @DisplayName("正常路径：合法 token 返回 true")
        void returnsTrueForValidToken() {
            String token = provider.generateAccessToken(1L, "PATIENT", Set.of("PATIENT"),
                    null, null, null, null, "t1", 1L, 0L);
            assertThat(provider.validateToken(token)).isTrue();
        }

        @Test
        @DisplayName("错误路径：无效 token 返回 false")
        void returnsFalseForInvalidToken() {
            assertThat(provider.validateToken("invalid.token.here")).isFalse();
        }

        @Test
        @DisplayName("错误路径：null token 返回 false")
        void returnsFalseForNullToken() {
            assertThat(provider.validateToken(null)).isFalse();
        }

        @Test
        @DisplayName("错误路径：空字符串返回 false")
        void returnsFalseForEmptyToken() {
            assertThat(provider.validateToken("")).isFalse();
        }

        @Test
        @DisplayName("错误路径：错误签名的 token 返回 false")
        void returnsFalseForWrongSignature() {
            JwtProperties otherProps = new JwtProperties();
            otherProps.setSigningSecret("another-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
            otherProps.setIssuer("cloudclinic");
            JwtTokenProvider otherProvider = new JwtTokenProvider(otherProps);

            String token = otherProvider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            assertThat(provider.validateToken(token)).isFalse();
        }

        @Test
        @DisplayName("错误路径：过期 token 返回 false")
        void returnsFalseForExpiredToken() throws InterruptedException {
            JwtProperties shortLivedProps = new JwtProperties();
            shortLivedProps.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
            shortLivedProps.setAccessTokenTtlSeconds(1L);
            shortLivedProps.setIssuer("cloudclinic");
            JwtTokenProvider shortLivedProvider = new JwtTokenProvider(shortLivedProps);

            String token = shortLivedProvider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            Thread.sleep(1500);

            assertThat(shortLivedProvider.validateToken(token)).isFalse();
        }
    }

    @Nested
    @DisplayName("claims 字段提取行为契约")
    class ClaimsExtraction {

        private Claims claims;

        @BeforeEach
        void createClaimsWithAllFields() {
            String token = provider.generateAccessToken(99L, "ADMIN", Set.of("ADMIN", "DOCTOR"),
                    10L, 20L, 30L, 40L, "hospital-A", 5L, 3L);
            claims = provider.parseClaims(token);
        }

        @Test
        @DisplayName("getAccountId 从 claims 取 accountId")
        void getAccountId() {
            assertThat(provider.getAccountId(claims)).isEqualTo(99L);
        }

        @Test
        @DisplayName("getActiveRole 从 claims 取 activeRole")
        void getActiveRole() {
            assertThat(provider.getActiveRole(claims)).isEqualTo("ADMIN");
        }

        @Test
        @DisplayName("getRoles 从 claims 取 roles 并转为 Set")
        void getRoles() {
            Set<String> roles = provider.getRoles(claims);
            assertThat(roles).containsExactlyInAnyOrder("ADMIN", "DOCTOR");
        }

        @Test
        @DisplayName("getPatientId 从 claims 取 patientId")
        void getPatientId() {
            assertThat(provider.getPatientId(claims)).isEqualTo(10L);
        }

        @Test
        @DisplayName("getStaffId 从 claims 取 staffId")
        void getStaffId() {
            assertThat(provider.getStaffId(claims)).isEqualTo(20L);
        }

        @Test
        @DisplayName("getDepartmentId 从 claims 取 departmentId")
        void getDepartmentId() {
            assertThat(provider.getDepartmentId(claims)).isEqualTo(30L);
        }

        @Test
        @DisplayName("getProfileId 从 claims 取 profileId")
        void getProfileId() {
            assertThat(provider.getProfileId(claims)).isEqualTo(40L);
        }

        @Test
        @DisplayName("getTenant 从 claims 取 tenant")
        void getTenant() {
            assertThat(provider.getTenant(claims)).isEqualTo("hospital-A");
        }

        @Test
        @DisplayName("getPermissionsVersion 从 claims 取 permissionsVersion")
        void getPermissionsVersion() {
            assertThat(provider.getPermissionsVersion(claims)).isEqualTo(5L);
        }

        @Test
        @DisplayName("getTokenVersion 从 claims 取 tokenVersion")
        void getTokenVersion() {
            assertThat(provider.getTokenVersion(claims)).isEqualTo(3L);
        }

        @Test
        @DisplayName("getExpiresAt 缺少 expiresAt claim 时回退到标准 exp")
        void getExpiresAtFallbackToExpiration() {
            Date expiration = Date.from(Instant.parse("2026-06-17T03:00:00Z"));
            Claims legacyClaims = Jwts.claims().expiration(expiration).build();
            assertThat(provider.getExpiresAt(legacyClaims)).isEqualTo(expiration.toInstant());
        }
    }

    @Nested
    @DisplayName("nullable claims 字段边界条件")
    class NullableClaimsFields {

        private Claims claims;

        @BeforeEach
        void createClaimsWithoutNullableFields() {
            String token = provider.generateAccessToken(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            claims = provider.parseClaims(token);
        }

        @Test
        @DisplayName("getPatientId 在 claims 无 patientId 时返回 null")
        void patientIdNull() {
            assertThat(provider.getPatientId(claims)).isNull();
        }

        @Test
        @DisplayName("getStaffId 在 claims 无 staffId 时返回 null")
        void staffIdNull() {
            assertThat(provider.getStaffId(claims)).isNull();
        }

        @Test
        @DisplayName("getDepartmentId 在 claims 无 departmentId 时返回 null")
        void departmentIdNull() {
            assertThat(provider.getDepartmentId(claims)).isNull();
        }

        @Test
        @DisplayName("getProfileId 在 claims 无 profileId 时返回 null")
        void profileIdNull() {
            assertThat(provider.getProfileId(claims)).isNull();
        }
    }

    @Nested
    @DisplayName("构造前置条件行为契约")
    class ConstructorPrecondition {

        @Test
        @DisplayName("密钥不满足 HMAC-SHA256 长度要求时抛 IllegalStateException")
        void throwsForShortSecret() {
            JwtProperties props = new JwtProperties();
            props.setSigningSecret("short");
            assertThatThrownBy(() -> new JwtTokenProvider(props))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("null 密钥时抛 IllegalStateException")
        void throwsForNullSecret() {
            JwtProperties props = new JwtProperties();
            props.setSigningSecret(null);
            assertThatThrownBy(() -> new JwtTokenProvider(props))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        @DisplayName("合法密钥构造成功")
        void succeedsForValidSecret() {
            JwtProperties props = new JwtProperties();
            props.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
            JwtTokenProvider p = new JwtTokenProvider(props);
            assertThat(p).isNotNull();
        }
    }

    @Nested
    @DisplayName("JwtProperties 默认值行为契约")
    class JwtPropertiesDefaults {

        @Test
        @DisplayName("accessTokenTtlSeconds 默认值为 1800")
        void accessTokenTtlSecondsDefault() {
            JwtProperties props = new JwtProperties();
            assertThat(props.getAccessTokenTtlSeconds()).isEqualTo(1800L);
        }

        @Test
        @DisplayName("refreshTokenTtlSeconds 默认值为 604800")
        void refreshTokenTtlSecondsDefault() {
            JwtProperties props = new JwtProperties();
            assertThat(props.getRefreshTokenTtlSeconds()).isEqualTo(604800L);
        }

        @Test
        @DisplayName("issuer 默认值为 cloudclinic")
        void issuerDefault() {
            JwtProperties props = new JwtProperties();
            assertThat(props.getIssuer()).isEqualTo("cloudclinic");
        }
    }
}
