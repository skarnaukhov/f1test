package com.example.f1.service;

import org.springframework.stereotype.Service;

@Service
public class OddsService {
    public int oddsFor(String eventId, String driverId) {
        int h = Math.abs((eventId + ":" + driverId).hashCode());
        int r = h % 3;
        return switch (r) { case 0 -> 2; case 1 -> 3; default -> 4; };
    }
}
