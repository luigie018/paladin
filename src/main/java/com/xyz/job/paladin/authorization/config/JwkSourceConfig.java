package com.xyz.job.paladin.authorization.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.*;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.springframework.core.io.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.OAuth2AuthorizationServerConfiguration;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;

@Configuration
public class JwkSourceConfig {

    private static final String PKCS12 = "PKCS12";

    @Bean
    public JWKSource<SecurityContext> jwkSource(@Value("${paladin.authorization.signing-key.location}") Resource location,
                                                @Value("${paladin.authorization.signing-key.alias}") String alias,
                                                @Value("${paladin.authorization.signing-key.password}") String password) throws Exception {

        // load the keystore
        KeyStore keyStore = KeyStore.getInstance(PKCS12);

        try (InputStream inputStream = location.getInputStream()) {
            keyStore.load(inputStream, password.toCharArray());
        }

        // retrieve the private key
        RSAPrivateKey privateKey = (RSAPrivateKey) keyStore.getKey(alias, password.toCharArray());

        // retrieve the public key
        RSAPublicKey publicKey = (RSAPublicKey)  keyStore.getCertificate(alias).getPublicKey();

        // convert rsa key pair into jwk
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                                  .privateKey(privateKey)
                                  .keyID(alias)
                                  .keyUse(KeyUse.SIGNATURE)
                                  .algorithm(JWSAlgorithm.RS256)
                                  .build();

        JWKSet jwkSet = new JWKSet(rsaKey);

        return (jwkSelector, securityContext) -> jwkSelector.select(jwkSet);
    }

    @Bean
    public JwtDecoder jwtDecoder(JWKSource<SecurityContext> jwkSource) {
        return OAuth2AuthorizationServerConfiguration.jwtDecoder(jwkSource);
    }
}
