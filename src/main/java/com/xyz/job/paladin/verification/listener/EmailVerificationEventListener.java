package com.xyz.job.paladin.verification.listener;

import com.xyz.job.paladin.notification.service.EmailService;
import com.xyz.job.paladin.verification.event.EmailVerificationRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class EmailVerificationEventListener {

    private final EmailService emailService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void hanlde(EmailVerificationRequestedEvent event) {
        String subject = "Verify your email address";

        String body = """
                Welcome!

                Please verify your email address using
                the following verification token:

                %s

                This token will expire in 24 hours.

                If you did not register an account,
                please ignore this email.
                """.formatted(event.token());

        emailService.sendEmail(event.email(), subject, body);
    }
}
