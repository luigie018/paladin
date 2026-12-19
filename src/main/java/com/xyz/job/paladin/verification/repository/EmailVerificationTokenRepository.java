package com.xyz.job.paladin.verification.repository;

import com.xyz.job.paladin.verification.entity.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {

    Optional<EmailVerificationToken> findByTokenHash(
            String tokenHash
    );

    Optional<EmailVerificationToken>
    findByAccount_IdAndConsumedAtIsNullAndRevokedAtIsNull(
            UUID accountId
    );
}