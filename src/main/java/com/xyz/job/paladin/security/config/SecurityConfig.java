package com.xyz.job.paladin.security.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String REGISTER_ENDPOINT = "/api/v1/accounts/register";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {

        PathPatternRequestMatcher registrationMatcher = PathPatternRequestMatcher.withDefaults()
                                                                                 .matcher(HttpMethod.POST,
                                                                                         REGISTER_ENDPOINT);

        http.csrf(csrf ->
                        csrf.ignoringRequestMatchers(registrationMatcher))
                            .authorizeHttpRequests(auth ->
                                    auth.dispatcherTypeMatchers(DispatcherType.ERROR)
                                            .permitAll()
                                            .requestMatchers(registrationMatcher)
                                            .permitAll()
                                            .requestMatchers(HttpMethod.GET, "/actuator/health")
                                            .permitAll()
                                            .anyRequest()
                                            .denyAll());

        return http.build();
    }
}
