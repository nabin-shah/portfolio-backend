package com.nabin.portfolio.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utility class for generating, parsing, and validating JWT tokens.
 *
 * Architecture notes:
 * - Tokens are signed with HMAC-SHA256 using a secret key from configuration.
 * - Token expiration is configurable (default 24 hours).
 * - This class is stateless and thread-safe — safe to inject as a singleton.
 * - Uses the jjwt library (io.jsonwebtoken) which is the standard for
 *   JWT handling in Spring Boot applications.
 */
@Component
public class JwtUtil {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtUtil(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /**
     * Generates a JWT token for the given username.
     *
     * @param username the authenticated user's username (stored as the subject claim)
     * @return a signed JWT string
     */
    public String generateToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    /**
     * Extracts the username (subject claim) from a JWT token.
     *
     * @param token the JWT string to parse
     * @return the username stored in the token's subject claim
     */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /**
     * Validates the token's signature and checks that it has not expired.
     *
     * @param token the JWT string to validate
     * @return true if the token is valid and not expired
     */
    public boolean isTokenValid(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // Token is malformed, expired, or has an invalid signature
            return false;
        }
    }

    /**
     * Returns the configured token expiration time in seconds.
     * Used in the login response to inform the client.
     */
    public long getExpirationSeconds() {
        return expirationMs / 1000;
    }

    /**
     * Internal helper to parse and verify token claims.
     */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
