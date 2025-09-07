package com.example.f1.api.dto;

import com.example.f1.domain.BetStatus;

import java.math.BigDecimal;

public record BetResponse(Long id, String userId, String eventId, String driverId, int odds, BigDecimal amount, BetStatus status) {}
