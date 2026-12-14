package com.finora.identity.config;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;

@Configuration
@EnableConfigurationProperties({FinoraJwtProperties.class, FinoraAuthProperties.class})
public class JwtConfig {

    @Bean
    JwtEncoder jwtEncoder(FinoraJwtProperties properties) {
        SecretKey key = hmacKey(properties.secret());
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new com.nimbusds.jose.jwk.JWKSet(
                new OctetSequenceKey.Builder(key)
                        .keyID("finora-hs256")
                        .algorithm(JWSAlgorithm.HS256)
                        .keyUse(KeyUse.SIGNATURE)
                        .build()));
        return new NimbusJwtEncoder(jwkSource);
    }

    @Bean
    JwtDecoder jwtDecoder(FinoraJwtProperties properties) {
        SecretKey key = hmacKey(properties.secret());
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).build();
        OAuth2TokenValidator<Jwt> validator = new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(properties.issuer()),
                new JwtClaimValidator<>(
                        "aud",
                        aud -> {
                            if (aud == null) {
                                return false;
                            }
                            if (aud instanceof java.util.Collection<?> collection) {
                                return collection.contains(properties.audience());
                            }
                            return properties.audience().equals(aud.toString());
                        }));
        decoder.setJwtValidator(validator);
        return decoder;
    }

    private static SecretKey hmacKey(String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}