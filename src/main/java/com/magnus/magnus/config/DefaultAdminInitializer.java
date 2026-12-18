package com.magnus.magnus.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.magnus.magnus.entity.User;
import com.magnus.magnus.repository.UserRepository;

/**
 * First-run safety net.
 *
 * Creates one Admin account ONLY when the users table is completely empty,
 * so a fresh database is never locked out. It never touches existing users
 * and never overwrites any password (this replaces the old
 * TemporaryPasswordReset class, which reset a password on every start).
 */
@Component
public class DefaultAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${magnus.default-admin.email:naziyanazu129@gmail.com}")
    private String adminEmail;

    @Value("${magnus.default-admin.password:Magnus@2027}")
    private String adminPassword;

    @Value("${magnus.default-admin.name:Administrator}")
    private String adminName;

    @Value("${magnus.default-admin.mobile:9999999999}")
    private String adminMobile;

    public DefaultAdminInitializer(UserRepository userRepository,
                                   PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (userRepository.count() > 0) {
            return;
        }

        User admin = new User();
        admin.setFullName(adminName);
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole("Admin");
        admin.setStatus("Active");
        admin.setMobileNumber(adminMobile);

        userRepository.save(admin);

        System.out.println("No users found - default admin created: "
                + adminEmail + "  (please change this password after login)");
    }
}
