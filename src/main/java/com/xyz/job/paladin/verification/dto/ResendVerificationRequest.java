package com.xyz.job.paladin.verification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ResendVerificationRequest(@NotBlank(message = "Email is required")
                                        @Email(message = "Invalid email address")
                                        String email) {}
