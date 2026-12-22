package com.xyz.job.paladin.security.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ACTUATOR_HEALTH_ENDPOINT = "/actuator/health";
    private static final String REGISTER_ENDPOINT = "/api/v1/accounts/register";
    private static final String VERIFY_EMAIL_ENDPOINT = "/api/v1/accounts/verify-email";
    private static final String RESEND_VERIFICATION_ENDPOINT = "/api/v1/accounts/resend-verification";
    private static final String CURRENT_ACCOUNT_ENDPOINT = "/api/v1/accounts/me";

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {

        PathPatternRequestMatcher registrationMatcher = PathPatternRequestMatcher.withDefaults()
                                                                                 .matcher(HttpMethod.POST,
                                                                                         REGISTER_ENDPOINT);

        PathPatternRequestMatcher verificationMatcher = PathPatternRequestMatcher.withDefaults()
                                                                                 .matcher(HttpMethod.POST,
                                                                                         VERIFY_EMAIL_ENDPOINT);

        PathPatternRequestMatcher resendVerificationMatcher = PathPatternRequestMatcher.withDefaults()
                                                                                       .matcher(HttpMethod.POST,
                                                                                               RESEND_VERIFICATION_ENDPOINT);

        PathPatternRequestMatcher currentAccountMatcher = PathPatternRequestMatcher.withDefaults()
                                                                                       .matcher(HttpMethod.GET,
                                                                                               CURRENT_ACCOUNT_ENDPOINT);

        http.csrf(csrf -> csrf.ignoringRequestMatchers(registrationMatcher, verificationMatcher,
                resendVerificationMatcher))
                .authorizeHttpRequests(auth ->
                            auth.dispatcherTypeMatchers(DispatcherType.ERROR)
                                .permitAll()

                                .requestMatchers(registrationMatcher, verificationMatcher, resendVerificationMatcher)
                                .permitAll()

                                .requestMatchers(HttpMethod.GET, ACTUATOR_HEALTH_ENDPOINT)
                                    .permitAll()

                                .requestMatchers(currentAccountMatcher)
                                    .authenticated()

                                .anyRequest()
                                    .denyAll())

                .formLogin(form ->
                        form.defaultSuccessUrl(CURRENT_ACCOUNT_ENDPOINT, false)
                                .permitAll());

        http.cors(Customizer.withDefaults());

        return http.build();
    }
}
