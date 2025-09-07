package com.example.f1.api;

import com.example.f1.api.dto.EventResponse;
import com.example.f1.api.dto.OutcomeRequest;
import com.example.f1.domain.BetStatus;
import com.example.f1.provider.dto.ExternalSession;
import com.example.f1.provider.dto.Filters;
import com.example.f1.service.EventsService;
import com.example.f1.service.OutcomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventsController {
    private final EventsService eventsService;
    private final OutcomeService outcomeService;

    @GetMapping
    public ResponseEntity<List<EventResponse>> list(
            @RequestParam(value = "sessionType", required = false) String sessionType,
            @RequestParam(value = "year", required = false) Integer year,
            @RequestParam(value = "country", required = false) String country
    ) {
        Map<Filters, String> filters = new HashMap<>();
        if (sessionType != null) filters.put(Filters.SESSION_TYPE, sessionType);
        if (year != null) filters.put(Filters.YEAR, String.valueOf(year));
        if (country != null) filters.put(Filters.COUNTRY, country);
        return ResponseEntity.ok(eventsService.listEvents(filters).stream().map(e -> toDto(e.session(), e.market())).toList());
    }

    @PostMapping("/{eventId}/outcome")
    public ResponseEntity<Map<String, Object>> processOutcome(@PathVariable String eventId, @Valid @RequestBody OutcomeRequest req) {
        var bets = outcomeService.processOutcome(eventId, req.winnerDriverId());
        long won = bets.stream().filter(b -> BetStatus.WON.equals(b.getStatus())).count();
        long lost = bets.size() - won;
        return ResponseEntity.ok(Map.of("eventId", eventId, "winnerDriverId", req.winnerDriverId(), "processedBets", bets.size(), "won", won, "lost", lost));
    }

    private EventResponse toDto(ExternalSession s, List<com.example.f1.service.EventsService.DriverMarket> m) {
        var market = m.stream().map(d -> new EventResponse.DriverMarketItem(d.driverId(), d.name(), d.odds())).toList();
        return new EventResponse(s.getId(), s.getSessionType(), s.getYear(), s.getCountry(), s.getName(), s.getCircuit(), s.getStartTime(), market);
    }
}
