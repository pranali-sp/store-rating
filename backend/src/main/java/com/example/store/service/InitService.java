package com.example.store.service;

import com.example.store.domain.Role;
import com.example.store.domain.User;
import com.example.store.repo.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class InitService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public InitService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @PostConstruct
    public void init() {
        users.findByEmail("admin@demo.com").ifPresentOrElse(u -> {}, () -> {
            User admin = User.builder()
                    .name("System Administrator Default User")
                    .email("admin@demo.com")
                    .password(encoder.encode("Admin@123"))
                    .address("HQ")
                    .role(Role.ADMIN)
                    .build();
            users.save(admin);
        });
    }
}
