package com.neusoft.cloudclinic.gateway.auth;

import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.springframework.stereotype.Component;

@Component
public class GatewayJwtVerifier {

    private final JwtTokenProvider jwtTokenProvider;

    public GatewayJwtVerifier(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public GatewayJwtClaims verify(String token) {
        try {
            Claims claims = jwtTokenProvider.parseClaims(token);
            GatewayJwtClaims gatewayClaims = new GatewayJwtClaims(
                    jwtTokenProvider.getAccountId(claims),
                    jwtTokenProvider.getActiveRole(claims),
                    jwtTokenProvider.getRoles(claims),
                    jwtTokenProvider.getPatientId(claims),
                    jwtTokenProvider.getStaffId(claims),
                    jwtTokenProvider.getDepartmentId(claims),
                    jwtTokenProvider.getProfileId(claims),
                    jwtTokenProvider.getTenant(claims),
                    jwtTokenProvider.getPermissionsVersion(claims),
                    jwtTokenProvider.getTokenVersion(claims),
                    jwtTokenProvider.getExpiresAt(claims));
            if (gatewayClaims.accountId() == null
                    || isBlank(gatewayClaims.activeRole())
                    || isBlank(gatewayClaims.tenant())) {
                throw new BusinessException(ErrorCode.AUTH_REQUIRED);
            }
            return gatewayClaims;
        } catch (ExpiredJwtException ex) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED);
        } catch (BusinessException ex) {
            throw ex;
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
