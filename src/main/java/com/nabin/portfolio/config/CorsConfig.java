package com.nabin.portfolio.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Global CORS configuration for the portfolio API.
 *
 * Architecture notes:
 * - Allows the React (Vite) frontend at localhost:5173 to call our API
 *   during local development, as specified in PROJECT_SPEC.md.
 * - Both "localhost" and "127.0.0.1" origins are allowed because browsers
 *   treat them as separate origins.
 * - Covers all endpoints (/**) with the standard HTTP methods needed
 *   for a REST API (GET, POST, PUT, DELETE, OPTIONS).
 * - OPTIONS is explicitly included to support CORS preflight requests.
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(
                        "http://localhost:5173",
                        "http://127.0.0.1:5173"
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
