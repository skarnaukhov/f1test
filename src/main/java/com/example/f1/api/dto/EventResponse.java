package com.example.f1.api.dto;

import java.util.List;

public record EventResponse(
        String id,
        String sessionType,
        Integer year,
        String country,
        String name,
        String circuit,
        String startTime,
        List<DriverMarketItem> driverMarket
) {
    public record DriverMarketItem(String driverId, String name, int odds) {}
}
