package com.xyz.job.paladin.authentication.registration.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistrationRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 254)
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 15, max = 128, message = "Password must contain between 15 and 128 characters")
        String password
) {

    @Override
    public String toString() {
        return "RegistrationRequest[email=" + email + ", password=[REDACTED]]";
    }

}
