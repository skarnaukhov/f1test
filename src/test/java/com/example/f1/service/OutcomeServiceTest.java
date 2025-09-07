package com.example.f1.service;

import com.example.f1.domain.Bet;
import com.example.f1.domain.BetStatus;
import com.example.f1.domain.EventOutcome;
import com.example.f1.domain.User;
import com.example.f1.repo.BetRepository;
import com.example.f1.repo.EventOutcomeRepository;
import com.example.f1.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class OutcomeServiceTest {
    EventOutcomeRepository outcomeRepository;
    BetRepository betRepository;
    UsersService usersService;
    OutcomeService service;

    @BeforeEach
    void setup() {
        outcomeRepository = mock(EventOutcomeRepository.class);
        betRepository = mock(BetRepository.class);
        usersService = mock(UsersService.class);
        service = new OutcomeService(outcomeRepository, betRepository, usersService);
    }

    @Test
    void processesOutcomeAndUpdatesBalances() {
        when(outcomeRepository.findByEventId("E1")).thenReturn(Optional.empty());
        Bet win = Bet.builder().id(1L).userId("1").eventId("E1").driverId("D1").amount(new BigDecimal("10.00")).odds(3).status(BetStatus.PENDING).build();
        Bet lost = Bet.builder().id(2L).userId("2").eventId("E1").driverId("D2").amount(new BigDecimal("10.00")).odds(2).status(BetStatus.PENDING).build();
        when(betRepository.findByEventId("E1")).thenReturn(List.of(win, lost));
        when(usersService.findByIdForUpdate("1")).thenReturn(User.builder().id("1").balance(new BigDecimal("50.00")).build());
        when(usersService.findByIdForUpdate("2")).thenReturn(User.builder().id("2").balance(new BigDecimal("50.00")).build());

        var bets = service.processOutcome("E1", "D1");
        assertThat(bets).hasSize(2);
        assertThat(win.getStatus()).isEqualTo(BetStatus.WON);
        assertThat(lost.getStatus()).isEqualTo(BetStatus.LOST);
        verify(usersService).updateUser(argThat(u -> u.getId().equals("1") && u.getBalance().compareTo(new BigDecimal("80.00")) == 0));
    }

    @Test
    void rejectsDoubleProcessing() {
        when(outcomeRepository.findByEventId("E1")).thenReturn(Optional.of(EventOutcome.builder().id(10L).eventId("E1").winnerDriverId("D1").build()));
        assertThatThrownBy(() -> service.processOutcome("E1", "D1")).isInstanceOf(IllegalStateException.class);
    }
}
