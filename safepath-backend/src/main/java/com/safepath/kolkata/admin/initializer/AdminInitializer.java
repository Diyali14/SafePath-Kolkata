package com.safepath.kolkata.admin.initializer;

import com.safepath.kolkata.user.entity.User;
import com.safepath.kolkata.user.entity.UserRole;
import com.safepath.kolkata.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${safepath.admin.initial-email:admin@safepathkolkata.org}")
    private String adminEmail;

    @Value("${safepath.admin.initial-password:Admin@SafePath2026}")
    private String adminPassword;

    @Value("${safepath.admin.initial-name:SafePath SuperAdmin}")
    private String adminName;

    @Value("${safepath.admin.initial-phone:+919830000000}")
    private String adminPhone;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String cleanEmail = adminEmail.toLowerCase().trim();

        if (userRepository.findByEmail(cleanEmail).isEmpty()) {
            User admin = User.builder()
                    .fullName(adminName)
                    .email(cleanEmail)
                    .phone(adminPhone)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .role(UserRole.ADMIN)
                    .enabled(true)
                    .build();

            userRepository.save(admin);
            log.info("Initialized default administrative account: {}", cleanEmail);
        } else {
            log.info("Admin account ({}) already verified.", cleanEmail);
        }
    }
}
