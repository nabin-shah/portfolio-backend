package com.nabin.portfolio.admin;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Seeds a default admin user on application startup if the admin_users
 * table is empty.
 *
 * Architecture notes:
 * - Credentials are loaded from environment variables (ADMIN_USERNAME,
 *   ADMIN_PASSWORD) with safe defaults for local development.
 * - The password is BCrypt-hashed before storage — never persisted in plaintext.
 * - Runs only once when the table is empty; subsequent startups skip seeding.
 * - Logs a warning when seeding occurs so the developer knows to change
 *   the default credentials in production.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class AdminSeedConfig {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Bean
    CommandLineRunner seedAdminUser() {
        return args -> {
            if (adminUserRepository.count() == 0) {
                AdminUser admin = AdminUser.builder()
                        .username(adminUsername)
                        .password(passwordEncoder.encode(adminPassword))
                        .role("ROLE_ADMIN")
                        .build();

                adminUserRepository.save(admin);

                log.warn("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
                log.warn("Default admin user '{}' has been seeded.", adminUsername);
                log.warn("Change the default credentials in production!");
                log.warn("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
            } else {
                log.info("Admin user already exists — skipping seed.");
            }
        };
    }
}
