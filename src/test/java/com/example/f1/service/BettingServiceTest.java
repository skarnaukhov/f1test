package com.example.f1.service;

import com.example.f1.domain.Bet;
import com.example.f1.domain.BetStatus;
import com.example.f1.domain.User;
import com.example.f1.repo.BetRepository;
import com.example.f1.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class BettingServiceTest {
    UsersService usersService;
    BetRepository betRepository;
    OddsService oddsService;
    BettingService service;

    @BeforeEach
    void setup() {
        usersService = mock(UsersService.class);
        betRepository = mock(BetRepository.class);
        oddsService = new OddsService();
        service = new BettingService(betRepository, oddsService,usersService);
    }


    @Test
    void rejectsWhenInsufficientBalance() {
        when(usersService.findByIdForUpdate("2")).thenReturn(User.builder().id("2").balance(new BigDecimal("5.00")).build());
        assertThatThrownBy(() -> service.placeBet("2", "E1", "D1", new BigDecimal("10.00"))).isInstanceOf(IllegalStateException.class);
    }
}
