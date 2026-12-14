package com.finora.identity.support;

import com.finora.identity.config.FinoraJwtProperties;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

@Component
public class TestJwtFactory {

    private final JwtEncoder jwtEncoder;
    private final FinoraJwtProperties jwtProperties;

    public TestJwtFactory(JwtEncoder jwtEncoder, FinoraJwtProperties jwtProperties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
    }

    public String bearerTokenForUser(UUID userId) {
        return "Bearer " + issue(userId.toString(), List.of());
    }

    public String bearerTokenWithRoles(UUID userId, String... roles) {
        return "Bearer " + issue(userId.toString(), List.of(roles));
    }

    private String issue(String subject, List<String> roles) {
        var now = java.time.Instant.now();
        JwtClaimsSet.Builder builder = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .audience(List.of(jwtProperties.audience()))
                .subject(subject)
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(15)));
        if (!roles.isEmpty()) {
            builder.claim("roles", roles);
        }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(header, builder.build())).getTokenValue();
    }

    public static String bearerHeader(String bearerToken) {
        return bearerToken.startsWith("Bearer ") ? bearerToken : "Bearer " + bearerToken;
    }
}