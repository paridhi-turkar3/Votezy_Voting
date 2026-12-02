package com.votezy.votezy_backend.service;

import com.votezy.votezy_backend.dto.AuthenticatedUser;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    public JwtService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public String generateToken(AuthenticatedUser user) {

        Instant now = Instant.now();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("votezy")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(1800))
                .subject(user.role() + ":" + user.id())
                .claim("userId", user.id())
                .claim("username", user.username())
                .claim("role", user.role());

        if (user.profileId() != null) {
            claims.claim("profileId", user.profileId());
        }

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(
                        header,
                        claims.build()
                )
        ).getTokenValue();
    }
}
