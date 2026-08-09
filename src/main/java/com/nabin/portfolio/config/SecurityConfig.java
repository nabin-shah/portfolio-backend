package com.nabin.portfolio.config;

import com.nabin.portfolio.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Central Spring Security configuration for the portfolio API.
 *
 * Architecture notes:
 * - Replaces the previous CorsConfig (WebMvcConfigurer) because Spring Security's
 *   filter chain runs before MVC filters, so CORS must be configured here to ensure
 *   preflight requests are handled correctly for secured endpoints.
 * - Uses stateless sessions (no server-side session storage) since authentication
 *   is handled entirely via JWT tokens.
 * - CSRF is disabled because the API is stateless and token-authenticated —
 *   CSRF protection is designed for session/cookie-based auth and would break
 *   our JWT flow.
 * - Authorization rules follow the principle of least privilege: only specific
 *   public endpoints are permitted; everything else requires ROLE_ADMIN.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CORS — use our CorsConfigurationSource bean below
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // CSRF — disabled for stateless JWT-based API
                .csrf(csrf -> csrf.disable())

                // Session — stateless (no server-side sessions)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Authorization rules
                .authorizeHttpRequests(auth -> auth
                        // Public read access to content endpoints
                        .requestMatchers(HttpMethod.GET,
                                "/api/projects/**",
                                "/api/certificates/**",
                                "/api/photos/**",
                                "/uploads/**"
                        ).permitAll()

                        // Public form submissions
                        .requestMatchers(HttpMethod.POST,
                                "/api/contact",
                                "/api/auth/login"
                        ).permitAll()

                        // Allow CORS preflight requests
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // Allow error dispatch to prevent 403 masking of actual exceptions (e.g. MaxUploadSize)
                        .requestMatchers("/error").permitAll()

                        // Everything else requires ROLE_ADMIN
                        .anyRequest().hasRole("ADMIN")
                )

                // Register our JWT filter before Spring's default auth filter
                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * CORS configuration that replaces the previous CorsConfig class.
     * Configured here so it applies to both secured and unsecured routes
     * within Spring Security's filter chain.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://127.0.0.1:5173",
                "http://localhost",
                "http://127.0.0.1"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * BCrypt password encoder used for hashing admin passwords.
     * Injected into AdminSeedConfig and used by Spring Security
     * for credential verification during login.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Exposes Spring's AuthenticationManager as a bean so it can be
     * injected into the AuthController for credential validation.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
