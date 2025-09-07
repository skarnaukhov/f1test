package com.example.f1.api.dto;

import jakarta.validation.constraints.NotBlank;

public record OutcomeRequest(@NotBlank String winnerDriverId) {}
