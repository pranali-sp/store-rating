package com.example.store.dto;

import com.example.store.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserDtos {
    public record CreateUserRequest(
            @NotBlank @Size(min=20, max=60) String name,
            @NotBlank @Email String email,
            @Size(max=400) String address,
            @NotBlank @Size(min=8, max=16)
            @Pattern(regexp = "^(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,16}$") String password,
            Role role
    ) {}
    public record UserSummary(Long id, String name, String email, String address, Role role, Double ownerRating) {}
}
