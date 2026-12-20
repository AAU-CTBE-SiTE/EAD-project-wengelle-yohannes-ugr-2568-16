package com.site.auth_service.config;

import com.site.auth_service.model.Role;
import com.site.auth_service.model.User;
import com.site.auth_service.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.name}")         private String adminName;
    @Value("${app.admin.email}")        private String adminEmail;
    @Value("${app.admin.password}")     private String adminPassword;
    @Value("${app.demo-user.email}")    private String demoEmail;
    @Value("${app.demo-user.password}") private String demoPassword;

    public UserSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createIfMissing(adminName, adminEmail, adminPassword, Role.ADMIN);

        if (!demoEmail.isBlank() && !demoPassword.isBlank()) {
            createIfMissing("Demo User", demoEmail, demoPassword, Role.USER);
        }
    }

    private void createIfMissing(String name, String email, String password, Role role) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = new User();
        user.setName(name);
        user.setEmail(email.trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        userRepository.save(user);
    }
}