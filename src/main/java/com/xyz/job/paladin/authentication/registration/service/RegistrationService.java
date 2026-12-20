package com.xyz.job.paladin.authentication.registration.service;

import com.xyz.job.paladin.account.entity.Account;
import com.xyz.job.paladin.account.repository.AccountRepository;
import com.xyz.job.paladin.authentication.registration.dto.RegistrationRequest;
import com.xyz.job.paladin.authentication.registration.dto.RegistrationResponse;
import com.xyz.job.paladin.authentication.registration.exception.AccountAlreadyExistsException;
import com.xyz.job.paladin.authorization.entity.AccountRole;
import com.xyz.job.paladin.authorization.entity.Role;
import com.xyz.job.paladin.authorization.enums.RoleType;
import com.xyz.job.paladin.authorization.repository.AccountRoleRepository;
import com.xyz.job.paladin.authorization.repository.RoleRepository;
import com.xyz.job.paladin.security.validation.PasswordValidator;
import com.xyz.job.paladin.verification.event.EmailVerificationRequestedEvent;
import com.xyz.job.paladin.verification.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class RegistrationService {

    private final PasswordValidator passwordValidator;
    private final PasswordEncoder passwordEncoder;
    private final AccountRepository accountRepository;
    private final RoleRepository roleRepository;
    private final AccountRoleRepository accountRoleRepository;
    private final EmailVerificationService emailVerificationService;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public RegistrationResponse register(RegistrationRequest request) {
        String email = normalizeEmail(request.email());

        passwordValidator.validate(request.password());

        if (accountRepository.existsByEmail(email)) {
            throw new AccountAlreadyExistsException();
        }

        Role defaultRole = roleRepository.findByCode(RoleType.USER).orElseThrow(() ->
                new IllegalStateException("Default USER role is not configured."));

        String passwordHash = passwordEncoder.encode(request.password());

        Account account = Account.register(email, passwordHash);

        Account savedAccount = accountRepository.save(account);

        String verificationToken = emailVerificationService.createVerificationToken(savedAccount.getId());

        eventPublisher.publishEvent(new EmailVerificationRequestedEvent(savedAccount.getEmail(), verificationToken));

        AccountRole accountRole = new AccountRole(savedAccount, defaultRole);

        accountRoleRepository.save(accountRole);

        return new RegistrationResponse(savedAccount.getId(), savedAccount.getEmail(),
                savedAccount.getStatus(), savedAccount.isEmailVerified(), savedAccount.getCreatedAt()
        );
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
