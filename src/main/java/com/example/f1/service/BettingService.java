package com.example.f1.service;

import com.example.f1.domain.Bet;
import com.example.f1.domain.BetStatus;
import com.example.f1.domain.User;
import com.example.f1.repo.BetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class BettingService {
    private final BetRepository betRepository;
    private final OddsService oddsService;
    private final UsersService usersService;

    @Transactional
    public Bet placeBet(String userId, String eventId, String driverId, BigDecimal amount) {
        log.debug("Placing bet for userId={}, eventId={}, driverId={}, amount={}", userId, eventId, driverId, amount);
        User user = usersService.findByIdForUpdate(userId);
        if (user.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance");
        }
        int odds = oddsService.oddsFor(eventId, driverId);
        user.setBalance(user.getBalance().subtract(amount));
        usersService.updateUser(user);
        Bet bet = Bet.builder()
                .userId(userId)
                .eventId(eventId)
                .driverId(driverId)
                .amount(amount)
                .odds(odds)
                .status(BetStatus.PENDING)
                .createdAt(OffsetDateTime.now())
                .build();
        return betRepository.save(bet);
    }
}
