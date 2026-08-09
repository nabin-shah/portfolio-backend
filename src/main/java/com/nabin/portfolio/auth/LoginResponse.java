package com.nabin.portfolio.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for the login response payload.
 * Returns the JWT token and its expiration time in seconds
 * so the frontend knows when to refresh or re-authenticate.
 */
@Getter
@Setter
@AllArgsConstructor
public class LoginResponse {

    private String token;
    private long expiresIn;
}
