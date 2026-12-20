package com.xyz.job.paladin.account.entity;

import com.xyz.job.paladin.account.enums.AccountStatus;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

@Getter
@Entity
@Table(name = "accounts", schema = "pld")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 254, unique = true)
    private String email;

    @Getter(AccessLevel.NONE)
    @ToString.Exclude
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AccountStatus status;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Date updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    private Account(String email, String passwordHash) {
        this.email = normalizeEmail(email);
        this.passwordHash = Objects.requireNonNull(passwordHash);
        this.status = AccountStatus.PENDING_VERIFICATION;
        this.emailVerified = false;
    }

    public static Account register(String email, String passwordHash) {
        return new Account(email, passwordHash);
    }

    public void verifyEmail() {
        if (status != AccountStatus.PENDING_VERIFICATION) {
            throw new IllegalStateException("Account is not pending verification");
        }

        this.emailVerified = true;
        this.status = AccountStatus.ACTIVE;
    }

    public void suspend() {
        if (status != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Only active accounts can be suspended");
        }

        this.status = AccountStatus.SUSPENDED;
    }

    public void reactivate() {
        if (status != AccountStatus.SUSPENDED || !emailVerified) {
            throw new IllegalStateException("Account cannot be reactivated");
        }
    }

    public void deactivate() {
        if (status == AccountStatus.ACTIVE) {
            this.status = AccountStatus.DEACTIVATED;
        }
    }

    public String passwordHashForAuthentication() {
        return this.passwordHash;
    }

    public void changePassword(String passwordHash) {
        this.passwordHash = Objects.requireNonNull(passwordHash);
    }

    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }

    private static String normalizeEmail(String email) {
        return Objects.requireNonNull(email)
                .strip()
                .toLowerCase(Locale.ROOT);
    }

}
