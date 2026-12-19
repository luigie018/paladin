package com.xyz.job.paladin.verification.entity;

import com.xyz.job.paladin.account.entity.Account;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Entity
@Table(name = "email_verification_tokens", schema = "pld")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EmailVerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Getter(AccessLevel.NONE)
    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "consumed_at")
    private Instant consumedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    private EmailVerificationToken(Account account, String tokenHash, Instant now, Duration validity) {
        if (validity.isZero() || validity.isNegative()) {
            throw new IllegalArgumentException("Token validity must be positive");
        }

        this.account = Objects.requireNonNull(account);
        this.tokenHash = Objects.requireNonNull(tokenHash);
        this.createdAt = now;
        this.expiresAt = now.plus(validity);
    }

    public static EmailVerificationToken create(Account account, String tokenHash, Instant now,
                                                Duration validity) {
        return new EmailVerificationToken(account, tokenHash, now, validity);
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }

    public boolean isConsumed() {
        return consumedAt != null;
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isValid(Instant now) {
        return !isExpired(now) && !isConsumed() && !isRevoked();
    }

    public void consume(Instant now) {
        if (!isValid(now)) {
            throw new IllegalStateException("Verification token is no longer valid");
        }

        this.consumedAt = now;
    }

    public void revoke(Instant now) {
        if (!isConsumed() && !isRevoked()) {
            this.revokedAt = now;
        }
    }
}
