package com.example.store.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StoreDtos {
    public record CreateStoreRequest(
            @NotBlank @Size(min=1, max=120) String name,
            @Size(max=400) String address,
            Long ownerId // optional
    ) {}
    public record StoreSummary(Long id, String name, String address, double overallRating, Double userRating) {}
}
