package com.nabin.portfolio.security;

import com.nabin.portfolio.admin.AdminUser;
import com.nabin.portfolio.admin.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Loads admin user details from the database for Spring Security authentication.
 *
 * Architecture notes:
 * - Implements Spring Security's UserDetailsService interface so that the
 *   AuthenticationManager can look up users during login.
 * - Converts our domain AdminUser entity into Spring Security's UserDetails,
 *   mapping the role string to a GrantedAuthority.
 * - Lives in the 'security' package because it's a security infrastructure
 *   concern, not business logic.
 */
@Service
@RequiredArgsConstructor
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AdminUser admin = adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Admin user not found: " + username));

        return new User(
                admin.getUsername(),
                admin.getPassword(),
                List.of(new SimpleGrantedAuthority(admin.getRole()))
        );
    }
}
