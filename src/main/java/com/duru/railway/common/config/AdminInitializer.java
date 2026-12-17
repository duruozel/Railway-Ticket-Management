package com.duru.railway.common.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.duru.railway.dataaccess.UserRepository;
import com.duru.railway.model.Role;
import com.duru.railway.model.User;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final String ADMIN_EMAIL = "admin@railway.com";
    private static final String ADMIN_PASSWORD = "admin123";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail(ADMIN_EMAIL)) {
            return;
        }

        User admin = new User("Ana", "Yönetici", ADMIN_EMAIL,
                passwordEncoder.encode(ADMIN_PASSWORD), Role.ADMIN);
        userRepository.save(admin);
    }
}
