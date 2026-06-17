package com.neusoft.cloudclinic.auth.application;

import com.neusoft.cloudclinic.auth.domain.UserAccount;
import com.neusoft.cloudclinic.auth.dto.InternalPatientLoginRequest;
import com.neusoft.cloudclinic.auth.dto.InternalPatientLoginResponse;
import com.neusoft.cloudclinic.auth.domain.AccountStatus;
import com.neusoft.cloudclinic.auth.domain.RefreshToken;
import com.neusoft.cloudclinic.auth.domain.RoleDefinition;
import com.neusoft.cloudclinic.auth.repository.RefreshTokenRepository;
import com.neusoft.cloudclinic.auth.repository.RoleDefinitionRepository;
import com.neusoft.cloudclinic.auth.repository.UserAccountRepository;
import com.neusoft.cloudclinic.common.api.ErrorCode;
import com.neusoft.cloudclinic.common.exception.BusinessException;
import com.neusoft.cloudclinic.common.security.JwtProperties;
import com.neusoft.cloudclinic.common.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.UUID;

@Service
public class PatientInternalLoginService {

    private static final String PATIENT_ROLE = "PATIENT";
    private static final String TOKEN_TYPE = "Bearer";
    private final UserAccountRepository userAccountRepository;
    private final RoleDefinitionRepository roleDefinitionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JwtProperties jwtProperties;

    public PatientInternalLoginService(UserAccountRepository userAccountRepository,
            RoleDefinitionRepository roleDefinitionRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder, JwtTokenProvider jwtTokenProvider, JwtProperties jwtProperties) {
        this.userAccountRepository = userAccountRepository;
        this.roleDefinitionRepository = roleDefinitionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public InternalPatientLoginResponse login(InternalPatientLoginRequest request) {
        UserAccount account = userAccountRepository.findByUsername(request.getAuthUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_REQUIRED));
        if (!passwordEncoder.matches(request.getPassword(), account.getPasswordHash())) {
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }
        ensureActive(account);
        String defaultRole = resolveDefaultRole(account);
        ensureRoleEnabled(defaultRole);
        ensurePatientIdentity(account, request.getPatientId());
        ensureRoleEnabled(PATIENT_ROLE);
        RefreshToken refreshToken = createRefreshToken(account);

        InternalPatientLoginResponse response = new InternalPatientLoginResponse();
        response.setAccessToken(jwtTokenProvider.generateAccessToken(account.getAccountId(), PATIENT_ROLE,
                account.getRoles(), account.getPatientId(), account.getStaffId(), account.getDepartmentId(),
                account.getProfileId(), account.getTenant(), valueOrZero(account.getPermissionsVersion()),
                valueOrZero(account.getTokenVersion())));
        response.setRefreshToken(refreshToken.getToken());
        response.setTokenType(TOKEN_TYPE);
        response.setExpiresIn(jwtProperties.getAccessTokenTtlSeconds());
        response.setActiveRole(PATIENT_ROLE);
        response.setRoles(new LinkedHashSet<>(account.getRoles()));
        response.setPermissionsVersion(valueOrZero(account.getPermissionsVersion()));
        response.setTokenVersion(valueOrZero(account.getTokenVersion()));
        return response;
    }

    private void ensureActive(UserAccount account) {
        if (account.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT);
        }
    }

    private String resolveDefaultRole(UserAccount account) {
        if (account.getDefaultRole() != null && account.hasRole(account.getDefaultRole())) {
            return account.getDefaultRole();
        }
        return account.getRoles().stream()
                .sorted()
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.STATE_CONFLICT));
    }

    private void ensurePatientIdentity(UserAccount account, Long patientId) {
        if (!account.hasRole(PATIENT_ROLE) || account.getPatientId() == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (patientId == null || !patientId.equals(account.getPatientId())) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT);
        }
    }

    private void ensureRoleEnabled(String roleCode) {
        RoleDefinition role = roleDefinitionRepository.findByRoleCode(roleCode)
                .orElseThrow(() -> new BusinessException(ErrorCode.STATE_CONFLICT));
        if (!role.isEnabled()) {
            throw new BusinessException(ErrorCode.STATE_CONFLICT);
        }
    }

    private RefreshToken createRefreshToken(UserAccount account) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setAccountId(account.getAccountId());
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiresAt(LocalDateTime.now().plusSeconds(jwtProperties.getRefreshTokenTtlSeconds()));
        refreshToken.setRevoked(false);
        refreshToken.setTokenVersion(valueOrZero(account.getTokenVersion()));
        return refreshTokenRepository.save(refreshToken);
    }

    private long valueOrZero(Long value) {
        return value == null ? 0L : value;
    }
}
