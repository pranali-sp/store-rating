package com.example.store.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AuthDtos {
    public record SignupRequest(
            @NotBlank @Size(min=20, max=60) String name,
            @NotBlank @Email String email,
            @NotBlank @Size(max=400) String address,
            @NotBlank @Size(min=8, max=16)
            @Pattern(regexp = "^(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,16}$") String password
    ) {}

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password
    ) {}

    public record JwtResponse(String token, String role, Long userId, String name) {}

    public record PasswordUpdateRequest(
            @NotBlank @Size(min=8, max=16)
            @Pattern(regexp = "^(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,16}$") String newPassword
    ) {}
}
