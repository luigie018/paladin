package com.xyz.job.paladin.authentication.registration.dto;

import com.xyz.job.paladin.account.enums.AccountStatus;

import java.time.Instant;
import java.util.UUID;

public record RegistrationResponse (
        UUID id,
        String email,
        AccountStatus status,
        boolean emailVerified,
        Instant createdAt
) {}
