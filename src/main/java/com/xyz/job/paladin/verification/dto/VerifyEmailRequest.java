package com.xyz.job.paladin.verification.dto;

import jakarta.validation.constraints.NotBlank;

public record VerifyEmailRequest(

        @NotBlank(message = "Verification token is required")
        String token
) {

    @Override
    public String toString() {
        return "VerifyEmailRequest[REDACTED]";
    }
}
