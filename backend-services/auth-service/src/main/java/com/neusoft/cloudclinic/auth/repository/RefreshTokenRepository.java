package com.neusoft.cloudclinic.auth.repository;

import com.neusoft.cloudclinic.auth.domain.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    List<RefreshToken> findByAccountIdAndRevokedFalse(Long accountId);

    @Modifying
    @Transactional
    int deleteByAccountIdAndRevokedFalse(Long accountId);

    @Modifying
    @Transactional
    int deleteByAccountId(Long accountId);
}
