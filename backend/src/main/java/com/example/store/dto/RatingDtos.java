package com.example.store.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class RatingDtos {
    public record SubmitRatingRequest(@Min(1) @Max(5) int value) {}
}
