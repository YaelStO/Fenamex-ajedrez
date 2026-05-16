package mx.femexajedrez.auth.config;

import mx.femexajedrez.auth.entity.User;
import mx.femexajedrez.auth.enums.Role;
import mx.femexajedrez.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminUserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;
    private final String adminEmail;

    public AdminUserInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:admin}") String adminUsername,
            @Value("${app.admin.password:admin123}") String adminPassword,
            @Value("${app.admin.email:admin@femexajedrez.mx}") String adminEmail) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.adminEmail = adminEmail;
    }

    @Override
    public void run(String... args) {
        User admin = userRepository.findByUsername(adminUsername)
            .orElseGet(() -> User.builder()
                .username(adminUsername)
                .email(adminEmail)
                .fullName("Administrador")
                .role(Role.ROLE_ADMIN)
                .enabled(true)
                .build());

        admin.setRole(Role.ROLE_ADMIN);
        admin.setEnabled(true);
        if (admin.getEmail() == null || admin.getEmail().isBlank()) {
            admin.setEmail(adminEmail);
        }
        if (admin.getFullName() == null || admin.getFullName().isBlank()) {
            admin.setFullName("Administrador");
        }
        if (admin.getPassword() == null || !passwordEncoder.matches(adminPassword, admin.getPassword())) {
            admin.setPassword(passwordEncoder.encode(adminPassword));
        }

        userRepository.save(admin);
    }
}
