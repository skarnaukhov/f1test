package com.example.f1.api;

import com.example.f1.api.dto.BetRequest;
import com.example.f1.api.dto.BetResponse;
import com.example.f1.api.dto.BalanceResponse;
import com.example.f1.api.dto.OutcomeRequest;
import com.example.f1.domain.Bet;
import com.example.f1.domain.BetStatus;
import com.example.f1.domain.User;
import com.example.f1.repo.UserRepository;
import com.example.f1.service.BettingService;
import com.example.f1.service.OutcomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/bets")
@RequiredArgsConstructor
public class BetsController {
    private final BettingService bettingService;

    @PostMapping
    public ResponseEntity<BetResponse> placeBet(@Valid @RequestBody BetRequest req) {
        Bet bet = bettingService.placeBet(req.userId(), req.eventId(), req.driverId(), req.amount());
        return ResponseEntity.ok(new BetResponse(bet.getId(), bet.getUserId(), bet.getEventId(), bet.getDriverId(), bet.getOdds(), bet.getAmount(), bet.getStatus()));
    }
}
