package com.neusoft.cloudclinic.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.crypto.SecretKey;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@EnableConfigurationProperties(JwtProperties.class)
public class JwtTokenProvider {

    private static final String PROFILE_ID = "profileId";
    private static final String PATIENT_ID = "patientId";
    private static final String STAFF_ID = "staffId";
    private static final String DEPARTMENT_ID = "departmentId";
    private static final String ACTIVE_ROLE = "activeRole";
    private static final String ROLES = "roles";

    private final JwtProperties properties;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
    }

    public String generateToken(CurrentUser user) {
        Instant expiresAt = calculateExpiresAt();
        return Jwts.builder()
                .issuer(properties.getIssuer())
                .subject(user.accountId() == null ? null : user.accountId().toString())
                .claim(PROFILE_ID, user.profileId())
                .claim(PATIENT_ID, user.patientId())
                .claim(STAFF_ID, user.staffId())
                .claim(DEPARTMENT_ID, user.departmentId())
                .claim(ACTIVE_ROLE, user.activeRole())
                .claim(ROLES, user.roles())
                .expiration(Date.from(expiresAt))
                .issuedAt(Date.from(Instant.now()))
                .signWith(secretKey())
                .compact();
    }

    public CurrentUser parseToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey())
                .requireIssuer(properties.getIssuer())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return new CurrentUser(
                parseLong(claims.getSubject()),
                getLongClaim(claims, PROFILE_ID),
                getLongClaim(claims, PATIENT_ID),
                getLongClaim(claims, STAFF_ID),
                getLongClaim(claims, DEPARTMENT_ID),
                claims.get(ACTIVE_ROLE, String.class),
                getRoles(claims),
                claims.getExpiration() == null ? null : claims.getExpiration().toInstant()
        );
    }

    public Instant calculateExpiresAt() {
        return Instant.now().plusSeconds(properties.getExpireMinutes() * 60);
    }

    private SecretKey secretKey() {
        return Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    private Long getLongClaim(Claims claims, String name) {
        Object value = claims.get(name);
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text) {
            return parseLong(text);
        }
        return null;
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Long.parseLong(value);
    }

    private Set<String> getRoles(Claims claims) {
        Object value = claims.get(ROLES);
        if (value instanceof List<?> values) {
            Set<String> roles = new LinkedHashSet<>();
            values.stream()
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .forEach(roles::add);
            return roles;
        }
        return Set.of();
    }
}
