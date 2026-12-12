package com.ebdp.config;

import com.ebdp.model.Role;
import com.ebdp.model.User;
import com.ebdp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(UserRepository users, PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:}") String adminUsername,
            @Value("${app.admin.email:}") String adminEmail,
            @Value("${app.admin.password:}") String adminPassword) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        if (adminUsername.isBlank() || adminEmail.isBlank() || adminPassword.length() < 12) {
            System.out.println("EBDP: no bootstrap administrator configured; set ADMIN_USERNAME, ADMIN_EMAIL and an ADMIN_PASSWORD of at least 12 characters to create one.");
            return;
        }
        if (users.existsByUsername(adminUsername) || users.existsByEmail(adminEmail)) {
            return;
        }
        User admin = new User(adminUsername, adminEmail, passwordEncoder.encode(adminPassword), Role.ADMIN);
        users.save(admin);
        System.out.println("EBDP: bootstrap administrator account created from environment configuration.");
    }
}
