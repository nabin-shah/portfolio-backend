package com.nabin.portfolio.auth;

import com.nabin.portfolio.security.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller for admin authentication.
 *
 * Architecture notes:
 * - POST /api/auth/login is publicly accessible (configured in SecurityConfig).
 * - Validates credentials against the database via Spring's AuthenticationManager.
 * - On success, generates a JWT token and returns it with the expiration time.
 * - On failure, returns a clean 401 response (no stack traces or internal details).
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    /**
     * POST /api/auth/login
     *
     * Authenticates an admin user and returns a JWT token.
     *
     * @param request validated login credentials
     * @return HTTP 200 with { token, expiresIn } on success, or 401 on failure
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            String token = jwtUtil.generateToken(authentication.getName());
            long expiresIn = jwtUtil.getExpirationSeconds();

            log.info("Admin '{}' authenticated successfully", authentication.getName());

            return ResponseEntity.ok(new LoginResponse(token, expiresIn));

        } catch (BadCredentialsException e) {
            log.warn("Failed login attempt for username '{}'", request.getUsername());

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "status", 401,
                            "error", "Invalid username or password"
                    ));
        }
    }
}
