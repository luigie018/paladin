package com.xyz.job.paladin.authorization.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;

@Configuration
public class RegisteredClientConfig {

    @Bean
    public RegisteredClientRepository registeredClientRepository() {

        RegisteredClient postmanClient = RegisteredClient.withId("web-client")
                                                         .clientId("paladin-web")
                                                         .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                                                         .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                                                         .redirectUri("http://localhost:5173/auth/callback")
                                                         .scope(OidcScopes.OPENID)
                                                         .scope(OidcScopes.PROFILE)
                                                         .clientSettings(ClientSettings.builder()
                                                                                       .requireProofKey(true)
                                                                                       .requireAuthorizationConsent(false)
                                                                                       .build())
                                                         .build();

        return new InMemoryRegisteredClientRepository(postmanClient);
    }
}