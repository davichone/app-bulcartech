package com.bulcartech.web.api.android.auth.service;

import com.bulcartech.web.security.AuthenticatedUser;
import com.bulcartech.web.api.android.auth.dto.AuthenticatedUserResponse;
import com.bulcartech.web.api.android.auth.dto.LoginResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class AndroidTokenService {

    private final JwtEncoder jwtEncoder;
    private final long accessTokenTtlSeconds;

    public AndroidTokenService(
            JwtEncoder jwtEncoder,
            @Value("${android.api.jwt.access-token-ttl-seconds:1800}") long accessTokenTtlSeconds) {
        if (accessTokenTtlSeconds < 60) {
            throw new IllegalArgumentException("La duración del token debe ser de al menos 60 segundos.");
        }
        this.jwtEncoder = jwtEncoder;
        this.accessTokenTtlSeconds = accessTokenTtlSeconds;
    }

    public LoginResponse issueToken(AuthenticatedUser user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(accessTokenTtlSeconds);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("bulcartech-api")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(user.getUsername())
                .claim("uid", user.getId())
                .claim("role", user.getRole())
                .claim("employeeId", user.getEmployeeId())
                .claim("name", user.getDisplayName())
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256).build(), claims
        )).getTokenValue();

        return new LoginResponse(
                token,
                "Bearer",
                accessTokenTtlSeconds,
                new AuthenticatedUserResponse(user.getId(), user.getUsername(), user.getRole(),
                        user.getEmployeeId(), user.getDisplayName())
        );
    }
}
