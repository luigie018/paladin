package com.xyz.job.paladin.authorization.entity;

import com.xyz.job.paladin.account.entity.Account;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;

@Getter
@Entity
@Table(name = "account_roles", schema = "pld")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AccountRole {

    @EmbeddedId
    private AccountRoleId id;

    @MapsId("accountId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @MapsId("roleId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt;

    public AccountRole(Account account, Role role) {
        this.account = Objects.requireNonNull(account);
        this.role = Objects.requireNonNull(role);

        this.id = new AccountRoleId(Objects.requireNonNull(account.getId()),
                Objects.requireNonNull(role.getId()));

        this.assignedAt = Instant.now();
    }
}