package com.example.store.service;

import com.example.store.domain.Role;
import com.example.store.domain.User;
import com.example.store.dto.AuthDtos.*;
import com.example.store.repo.UserRepository;
import com.example.store.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.*;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.jwt = jwt;
    }

    public JwtResponse signup(@Valid SignupRequest req) {
        users.findByEmail(req.email()).ifPresent(u -> { throw new ResponseStatusException(CONFLICT, "Email already exists"); });
        User user = User.builder()
                .name(req.name())
                .email(req.email())
                .address(req.address())
                .password(encoder.encode(req.password()))
                .role(Role.USER)
                .build();
        users.save(user);
        String token = jwt.generate(user);
        return new JwtResponse(token, user.getRole().name(), user.getId(), user.getName());
    }

    public JwtResponse login(@Valid LoginRequest req) {
        User user = users.findByEmail(req.email()).orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Invalid credentials"));
        if (!encoder.matches(req.password(), user.getPassword()))
            throw new ResponseStatusException(UNAUTHORIZED, "Invalid credentials");
        String token = jwt.generate(user);
        return new JwtResponse(token, user.getRole().name(), user.getId(), user.getName());
    }

    public void updatePassword(Long userId, @Valid PasswordUpdateRequest req) {
        User user = users.findById(userId).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "User not found"));
        user.setPassword(encoder.encode(req.newPassword()));
        users.save(user);
    }
}
