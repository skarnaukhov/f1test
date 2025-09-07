package com.example.f1.service;

import com.example.f1.provider.F1Provider;
import com.example.f1.provider.dto.ExternalDriver;
import com.example.f1.provider.dto.ExternalSession;
import com.example.f1.provider.dto.Filters;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventsService {
    private final F1Provider provider;
    private final OddsService oddsService;

    public List<EventWithMarket> listEvents(Map<Filters, String> filters) {
        List<ExternalSession> sessions = provider.listSessions(filters);
        log.debug("listEvents: sessions={}", sessions);
        Map<Integer, List<ExternalDriver>> driversByYear = sessions.stream()
                .map(ExternalSession::getYear)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toMap(y -> y, provider::listDriversForYear));
        log.debug("listEvents: driversByYear={}", driversByYear);
        List<EventWithMarket> result = new ArrayList<>();
        for (ExternalSession s : sessions) {
            List<ExternalDriver> drivers = driversByYear.getOrDefault(s.getYear(), List.of());
            List<DriverMarket> market = drivers.stream()
                    .map(d -> new DriverMarket(d.getId(), d.getFullName(), oddsService.oddsFor(s.getId(), d.getId())))
                    .toList();
            result.add(new EventWithMarket(s, market));
        }
        return result;
    }

    public record DriverMarket(String driverId, String name, int odds) {}
    public record EventWithMarket(ExternalSession session, List<DriverMarket> market) {}
}
