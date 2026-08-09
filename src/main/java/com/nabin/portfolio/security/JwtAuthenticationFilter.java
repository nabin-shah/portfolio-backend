package com.nabin.portfolio.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT authentication filter that intercepts every HTTP request to check
 * for a valid Bearer token in the Authorization header.
 *
 * Architecture notes:
 * - Extends OncePerRequestFilter to guarantee single execution per request.
 * - If a valid token is found, it loads the user details and sets the
 *   authentication in SecurityContextHolder so downstream filters and
 *   controllers see the request as authenticated.
 * - If no token is present or the token is invalid, the filter passes
 *   through silently — Spring Security's authorization rules then decide
 *   whether the request is allowed (public endpoint) or denied (403/401).
 * - Registered in SecurityConfig before UsernamePasswordAuthenticationFilter.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final AdminUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        // Extract the Authorization header
        String authHeader = request.getHeader("Authorization");

        // Skip if no Bearer token is present
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            if (jwtUtil.isTokenValid(token)) {
                String username = jwtUtil.extractUsername(token);

                // Only set authentication if not already authenticated in this request
                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("JWT authenticated user '{}' with authorities {} for {}",
                            username, userDetails.getAuthorities(), request.getRequestURI());
                }
            } else {
                log.warn("Invalid JWT token for request to {}", request.getRequestURI());
            }
        } catch (Exception e) {
            // Log the specific failure reason but don't throw —
            // let Spring Security handle the unauthorized response
            log.warn("JWT authentication failed for {}: [{}] {}",
                    request.getRequestURI(), e.getClass().getSimpleName(), e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
