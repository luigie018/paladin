package com.xyz.job.paladin.security.validation;

import com.xyz.job.paladin.common.exception.InvalidPasswordException;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class PasswordValidator {

    private static final int MIN_PASSWORD_LENGTH = 15;
    private static final int MAX_PASSWORD_BYTES = 72;

    public void validate(String password) {

        if (password == null || password.isBlank()) {
            throw new InvalidPasswordException("Password is required");
        }

        if (password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH) {
            throw new InvalidPasswordException("Password must contain at least 15 characters");
        }

        int passwordBytes = password.getBytes(StandardCharsets.UTF_8).length;

        if (passwordBytes > MAX_PASSWORD_BYTES) {
            throw new InvalidPasswordException("Password must not exceed 72 bytes");
        }
    }
}
