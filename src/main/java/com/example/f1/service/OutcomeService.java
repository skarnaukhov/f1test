package com.example.f1.service;

import com.example.f1.domain.Bet;
import com.example.f1.domain.BetStatus;
import com.example.f1.domain.EventOutcome;
import com.example.f1.domain.User;
import com.example.f1.repo.BetRepository;
import com.example.f1.repo.EventOutcomeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutcomeService {
    private final EventOutcomeRepository outcomeRepository;
    private final BetRepository betRepository;
    private final UsersService usersService;

    @Transactional
    public List<Bet> processOutcome(String eventId, String winnerDriverId) {
        outcomeRepository.findByEventId(eventId).ifPresent(o -> { throw new IllegalStateException("Outcome already processed"); });
        outcomeRepository.save(EventOutcome.builder()
                .eventId(eventId)
                .winnerDriverId(winnerDriverId)
                .processedAt(OffsetDateTime.now())
                .build());
        List<Bet> bets = betRepository.findByEventId(eventId);
        for (Bet bet : bets) {
            if (winnerDriverId.equals(bet.getDriverId())) {
                bet.setStatus(BetStatus.WON);
                java.math.BigDecimal win = bet.getAmount().multiply(java.math.BigDecimal.valueOf(bet.getOdds()));
                User u = usersService.findByIdForUpdate(bet.getUserId());
                u.setBalance(u.getBalance().add(win));
                usersService.updateUser(u);
            } else {
                bet.setStatus(BetStatus.LOST);
            }
            betRepository.save(bet);
        }
        return bets;
    }
}
