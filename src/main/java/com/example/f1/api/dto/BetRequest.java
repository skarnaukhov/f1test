package com.example.f1.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record BetRequest(
        @NotNull String userId,
        @NotBlank String eventId,
        @NotBlank String driverId,
        @NotNull @Min(1) BigDecimal amount
) {}
