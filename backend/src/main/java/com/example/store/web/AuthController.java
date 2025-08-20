package com.example.store.web;

import com.example.store.dto.AuthDtos.*;
import com.example.store.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/signup")
    public ResponseEntity<JwtResponse> signup(@Valid @RequestBody SignupRequest req) {
        return ResponseEntity.ok(auth.signup(req));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(auth.login(req));
    }

    @PostMapping("/password")
    public ResponseEntity<Void> updatePassword(@RequestHeader("X-User-Id") Long userId,
                                               @Valid @RequestBody PasswordUpdateRequest req) {
        auth.updatePassword(userId, req);
        return ResponseEntity.ok().build();
    }
}
