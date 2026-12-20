package com.xyz.job.paladin.authentication.service;

import com.xyz.job.paladin.account.entity.Account;
import com.xyz.job.paladin.account.enums.AccountStatus;
import com.xyz.job.paladin.account.repository.AccountRepository;
import com.xyz.job.paladin.authorization.repository.AccountRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaladinUserDetailsService implements UserDetailsService {

    private static final String ROLE_PREFIX = "ROLE_";

    private final AccountRepository accountRepository;

    private final AccountRoleRepository accountRoleRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        Account account = accountRepository.findByEmail(username).orElseThrow(() ->
                new UsernameNotFoundException("Account not found."));

        List<GrantedAuthority> authorities = accountRoleRepository.findRolesByAccountId(account.getId())
                                                                  .stream()
                                                                  .map(role ->
                                                                          new SimpleGrantedAuthority(
                                                                                  ROLE_PREFIX + role.getCode().name()))
                                                                  .collect(Collectors.toList());

        return User.withUsername(account.getEmail())
                   .password(account.passwordHashForAuthentication())
                   .disabled(account.getStatus() != AccountStatus.ACTIVE || !account.isEmailVerified())
                   .accountLocked(account.getStatus() == AccountStatus.SUSPENDED)
                   .authorities(authorities)
                   .build();
    }
}
