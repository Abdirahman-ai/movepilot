
package com.movepilot.config;

import com.movepilot.entity.AdminUser;
import com.movepilot.repository.AdminUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
@ConditionalOnProperty(
        name = "ADMIN_BOOTSTRAP_ENABLED",
        havingValue = "true"
)
public class AdminUserInitializer implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(AdminUserInitializer.class);

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_FULL_NAME:}")
    private String fullName;

    @Value("${ADMIN_EMAIL:}")
    private String email;

    @Value("${ADMIN_PASSWORD:}")
    private String password;

    public AdminUserInitializer(
            AdminUserRepository adminUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (adminUserRepository.count() > 0) {
            log.info("Administrator already exists. Skipping initialization.");
            return;
        }

        if (fullName.isBlank() || email.isBlank()
                || password.isBlank()) {
            throw new IllegalStateException(
                    "Administrator credentials must be configured."
            );
        }

        if (password.length() < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "Administrator password must contain at least "
                    + "12 characters and no more than 72 UTF-8 bytes."
            );
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        String passwordHash =
                passwordEncoder.encode(password);

        AdminUser adminUser = new AdminUser(
                fullName.trim(),
                normalizedEmail,
                passwordHash
        );

        adminUserRepository.save(adminUser);

        log.info("Initial administrator account created successfully.");
    }
}
