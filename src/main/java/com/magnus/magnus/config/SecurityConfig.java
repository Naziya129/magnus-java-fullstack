
package com.magnus.magnus.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.magnus.magnus.entity.User;
import com.magnus.magnus.repository.UserRepository;

@Configuration
public class SecurityConfig {

    // Matches a valid BCrypt hash ($2a$ / $2b$ / $2y$, cost, 53 chars)
    private static final java.util.regex.Pattern BCRYPT_PATTERN =
            java.util.regex.Pattern.compile("^\\$2[aby]\\$\\d{2}\\$.{53}$");

    private final UserRepository userRepository;

    public SecurityConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Password encoder
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Load user details from MySQL
    @Bean
    public UserDetailsService userDetailsService() {

        return email -> {

            if (email == null || email.trim().isEmpty()) {
                throw new UsernameNotFoundException("Email is required");
            }

            User user = userRepository
                    .findByEmailIgnoreCase(email.trim())
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "User not found"));

            // Legacy accounts may still hold a plain-text password
            // (created before BCrypt was added, or typed into MySQL
            // directly). BCrypt can never match those, so upgrade the
            // stored value once; the user then logs in with the same
            // password they already know.
            String storedPassword = user.getPassword();

            if (storedPassword != null
                    && !BCRYPT_PATTERN.matcher(storedPassword).matches()) {

                storedPassword = passwordEncoder().encode(storedPassword);
                user.setPassword(storedPassword);
                userRepository.save(user);
            }

            // Check account status
            boolean active = user.getStatus() != null
                    && user.getStatus().trim()
                            .equalsIgnoreCase("Active");

            // Get user role
            String role = user.getRole();

            if (role == null || role.trim().isEmpty()) {
                role = "USER";
            }

            role = role.trim()
                    .toUpperCase()
                    .replaceAll("[^A-Z0-9_]", "_");

            // Return authenticated user details
            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getEmail().trim())
                    .password(storedPassword)
                    .authorities("ROLE_" + role)
                    .disabled(!active)
                    .build();
        };
    }

    // Main security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            // Page access permissions
            .authorizeHttpRequests(auth -> auth

                // Public pages
                .requestMatchers(
                        "/login",
                        "/forgot-password",
                        "/forgot-password/**",
                        "/reset-password",
                        "/reset-password/**",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/webjars/**",
                        "/favicon.ico"
                ).permitAll()

                // Admin-only pages
                .requestMatchers("/admin/**")
                .hasRole("ADMIN")

                // All other pages require login
                .anyRequest().authenticated()
            )

            // Login configuration
            .formLogin(form -> form

                .loginPage("/login")
                .loginProcessingUrl("/login")

                .usernameParameter("username")
                .passwordParameter("password")

                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")

                .permitAll()
            )

            // Logout configuration
            .logout(logout -> logout

                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")

                .invalidateHttpSession(true)
                .clearAuthentication(true)
                .deleteCookies("JSESSIONID")

                .permitAll()
            );

        // CSRF protection remains enabled by default
        return http.build();
    }
}
