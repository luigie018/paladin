package com.xyz.job.paladin.verification.repository;

import com.xyz.job.paladin.verification.entity.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, UUID> {

    Optional<EmailVerificationToken> findByTokenHash(String tokenHash);

    Optional<EmailVerificationToken> findByAccount_IdAndConsumedAtIsNullAndRevokedAtIsNull(UUID accountId);

    @Query("""
            SELECT t.account.id
            FROM EmailVerificationToken t
            WHERE t.tokenHash = :tokenHash
    """)
    Optional<UUID> findAccountByTokenHash(@Param("tokenHash") String tokenHash);
}