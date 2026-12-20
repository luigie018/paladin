package com.xyz.job.paladin.verification.service;

import com.xyz.job.paladin.account.entity.Account;
import com.xyz.job.paladin.account.enums.AccountStatus;
import com.xyz.job.paladin.account.repository.AccountRepository;
import com.xyz.job.paladin.verification.entity.EmailVerificationToken;
import com.xyz.job.paladin.verification.repository.EmailVerificationTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final AccountRepository accountRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final VerificationTokenGenerator tokenGenerator;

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
}
