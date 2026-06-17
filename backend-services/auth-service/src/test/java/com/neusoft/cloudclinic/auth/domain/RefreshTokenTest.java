package com.neusoft.cloudclinic.auth.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class RefreshTokenTest {

    @Test
    void usableWhenNotRevokedAndExpiresAfterNow() {
        RefreshToken token = new RefreshToken();
        LocalDateTime now = LocalDateTime.of(2026, 6, 17, 10, 0);
        token.setRevoked(false);
        token.setExpiresAt(now.plusSeconds(1));

        assertThat(token.isUsable(now)).isTrue();
    }

    @Test
    void unusableWhenRevokedExpiredOrMissingExpiration() {
        LocalDateTime now = LocalDateTime.of(2026, 6, 17, 10, 0);
        RefreshToken revoked = token(true, now.plusMinutes(1));
        RefreshToken expired = token(false, now);
        RefreshToken missingExpiration = token(false, null);

        assertThat(revoked.isUsable(now)).isFalse();
        assertThat(expired.isUsable(now)).isFalse();
        assertThat(missingExpiration.isUsable(now)).isFalse();
    }

    @Test
    void revokeMarksTokenRevoked() {
        RefreshToken token = token(false, LocalDateTime.of(2026, 6, 17, 10, 1));

        token.revoke();

        assertThat(token.getRevoked()).isTrue();
    }

    private RefreshToken token(boolean revoked, LocalDateTime expiresAt) {
        RefreshToken token = new RefreshToken();
        token.setRevoked(revoked);
        token.setExpiresAt(expiresAt);
        return token;
    }
}
