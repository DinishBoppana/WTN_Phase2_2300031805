package com.upms.auth.config;

import com.upms.auth.entity.AuthUser;
import com.upms.auth.repository.AuthUserRepository;
import com.upms.common.enums.Role;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AuthDataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AuthDataInitializer.class);
    private final AuthUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedEnabled;

    public AuthDataInitializer(AuthUserRepository repository,
                               PasswordEncoder passwordEncoder,
                               @Value("${upms.seed.enabled:true}") boolean seedEnabled) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.seedEnabled = seedEnabled;
    }

    @Override
    public void run(String... args) {
        if (!seedEnabled) return;
        seed("admin@upms.edu", "Dr. System Administrator", "Admin@1234", Role.ADMIN);
        seed("officer@upms.edu", "Prof. Meera Nair", "Officer@1234", Role.PLACEMENT_OFFICER);
        seed("recruiter@techcorp.com", "Rohan Kulkarni", "Recruiter@1234", Role.RECRUITER);
        seed("recruiter@cloudscale.io", "Ananya Verma", "Recruiter@1234", Role.RECRUITER);
        seed("aarav.sharma@upms.edu", "Aarav Sharma", "Student@1234", Role.STUDENT);
        seed("priya.patel@upms.edu", "Priya Patel", "Student@1234", Role.STUDENT);
        seed("karthik.reddy@upms.edu", "Karthik Reddy", "Student@1234", Role.STUDENT);
        seed("diya.menon@upms.edu", "Diya Menon", "Student@1234", Role.STUDENT);
    }

    private void seed(String email, String fullName, String rawPassword, Role role) {
        if (repository.existsByEmailIgnoreCase(email)) return;
        AuthUser u = new AuthUser();
        u.setEmail(email);
        u.setFullName(fullName);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setRole(role);
        u.setActive(true);
        repository.save(u);
        log.info("Seeded dev auth user: {} ({})", email, role);
    }
}
