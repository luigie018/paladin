package com.xyz.job.paladin.verification.controller;


import com.xyz.job.paladin.verification.dto.ResendVerificationRequest;
import com.xyz.job.paladin.verification.dto.VerifyEmailRequest;
import com.xyz.job.paladin.verification.exception.InvalidVerificationTokenException;
import com.xyz.job.paladin.verification.service.EmailVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/accounts")
public class EmailVerificationController {

    private final EmailVerificationService emailVerificationService;

    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        emailVerificationService.verifyEmail(request.token());
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(InvalidVerificationTokenException.class)
    public ResponseEntity<Void> handleInvalidToken() {
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<Void> resendVerificationEmail(@Valid @RequestBody ResendVerificationRequest request) {
        emailVerificationService.resendVerificationEmail(request.email());
        return ResponseEntity.noContent().build();
    }
}
