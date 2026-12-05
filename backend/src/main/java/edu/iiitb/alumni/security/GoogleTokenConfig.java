package edu.iiitb.alumni.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.util.List;

@Configuration
public class GoogleTokenConfig {

    @Value("${app.google.client-id}")
    private String clientId;

    @Bean
    public JwtDecoder jwtDecoder() {
        if (clientId == null || clientId.isBlank())
            throw new IllegalStateException(
                    "app.google.client-id is not set — add GOOGLE_CLIENT_ID=<id> to your .env file");

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
                .build();

        OAuth2TokenValidator<Jwt> validator = new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefault(),       // validates exp and nbf
                this::validateIssuer,                // "https://accounts.google.com" or "accounts.google.com"
                new JwtClaimValidator<Object>("aud", aud -> {
                    // Google ID tokens carry aud as a plain String; OAuth2 spec also allows List
                    if (aud instanceof String s) return clientId.equals(s);
                    if (aud instanceof List<?> list) return list.contains(clientId);
                    return false;
                }),
                new JwtClaimValidator<Boolean>("email_verified", Boolean.TRUE::equals)
        );
        decoder.setJwtValidator(validator);
        return decoder;
    }

    private OAuth2TokenValidatorResult validateIssuer(Jwt token) {
        String iss = token.getIssuer() != null ? token.getIssuer().toString() : "";
        if ("https://accounts.google.com".equals(iss) || "accounts.google.com".equals(iss))
            return OAuth2TokenValidatorResult.success();
        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error("invalid_issuer", "Token issuer must be accounts.google.com", null));
    }
}
