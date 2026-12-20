package com.xyz.job.paladin.account.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
public class CurrentAccountController {

    @GetMapping("/me")
    public String me(Authentication authentication) {
        return authentication.getName();
    }
}
