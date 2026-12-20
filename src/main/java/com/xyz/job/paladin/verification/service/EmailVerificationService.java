package com.xyz.job.paladin.verification.service;

import com.xyz.job.paladin.account.entity.Account;
import com.xyz.job.paladin.account.enums.AccountStatus;
import com.xyz.job.paladin.account.repository.AccountRepository;
import com.xyz.job.paladin.verification.entity.EmailVerificationToken;
import com.xyz.job.paladin.verification.event.EmailVerificationRequestedEvent;
import com.xyz.job.paladin.verification.exception.InvalidVerificationTokenException;
import com.xyz.job.paladin.verification.repository.EmailVerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final AccountRepository accountRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final VerificationTokenGenerator tokenGenerator;
    private final ApplicationEventPublisher eventPublisher;

    private static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);

    @Transactional
    public String createVerificationToken(UUID accountId) {

        // retrieve the account
        Account account = accountRepository.findByIdForUpdate(accountId).orElseThrow(() ->
                new IllegalArgumentException("Account not found"));

        // validate the account status
        if (account.getStatus() != AccountStatus.PENDING_VERIFICATION) {
            throw new IllegalStateException("Account is not pending verification");
        }

        Instant now = Instant.now();

        // revoke the previous outstanding token
        tokenRepository.findByAccount_IdAndConsumedAtIsNullAndRevokedAtIsNull(accountId)
                .ifPresent(previousToken -> {
                    previousToken.revoke(now);
                    tokenRepository.flush();
                });

        // generate and hash the token
        String rawToken = tokenGenerator.generate();
        String tokenHash = tokenGenerator.hash(rawToken);

        // create the new entity
        EmailVerificationToken verificationToken = EmailVerificationToken.create(
                account,
                tokenHash,
                now,
                Duration.ofHours(24)
        );

        // persist the entity
        tokenRepository.save(verificationToken);

        return rawToken;
    }

    @Transactional
    public void verifyEmail(String rawToken) {

        // validate input
        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidVerificationTokenException();
        }

        // hash the raw token
        String tokenHash = tokenGenerator.hash(rawToken);

        // find the associated account id
        UUID accountId = tokenRepository.findAccountByTokenHash(tokenHash)
                .orElseThrow(InvalidVerificationTokenException::new);

        // lock the account
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(InvalidVerificationTokenException::new);

        // retrieve the token
        EmailVerificationToken token = tokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(InvalidVerificationTokenException::new);

        Instant now = Instant.now();

        // validate the token
        if (!token.isValid(now)) {
            throw new InvalidVerificationTokenException();
        }

        // consume the token
        token.consume(now);

        // activate the account
        account.verifyEmail();
    }

    @Transactional
    public void resendVerificationEmail(String email) {
        // find and lock account
        Optional<Account> accountOptional = accountRepository.findByEmailForUpdate(email);

        if (accountOptional.isEmpty()) {
            return;
        }

        Account account = accountOptional.get();

        // check account status
        if (account.getStatus() != AccountStatus.PENDING_VERIFICATION) {
            return;
        }

        Instant now = Instant.now();

        // find the outstanding token
        Optional<EmailVerificationToken> previousToken =
                tokenRepository.findByAccount_IdAndConsumedAtIsNullAndRevokedAtIsNull(account.getId());

        // check resend cooldown

        if (previousToken.isPresent()) {

            Instant nexAllowedResend = previousToken.get()
                                                    .getCreatedAt()
                                                    .plus(RESEND_COOLDOWN);

            if (now.isBefore(nexAllowedResend)) {
                return;
            }
        }

        // Reuse existing token creation logic
        String rawToken = createVerificationToken(account.getId());

        // publish verification email event
        eventPublisher.publishEvent(new EmailVerificationRequestedEvent(account.getEmail(), rawToken));

    }
}
