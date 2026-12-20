package com.xyz.job.paladin.verification.event;

public record EmailVerificationRequestedEvent(String email, String token){

    @Override
    public String toString() {
        return "EmailVerificationRequestedEvent[REDACTED]";
    }
}
