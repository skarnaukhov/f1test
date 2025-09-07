package com.example.f1.api;

import com.example.f1.api.dto.BetRequest;
import com.example.f1.api.dto.OutcomeRequest;
import com.example.f1.domain.Bet;
import com.example.f1.domain.BetStatus;
import com.example.f1.repo.UserRepository;
import com.example.f1.service.BettingService;
import com.example.f1.service.OutcomeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = BetsController.class)
class BetsControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    @MockBean BettingService bettingService;
    @MockBean OutcomeService outcomeService;
    @MockBean UserRepository userRepository;

    @Test
    void postBets_invalidPayload_returns400() throws Exception {
        String json = "{\"userId\":1,\"eventId\":\"\",\"driverId\":\"D\",\"amount\":0}";
        mvc.perform(post("/api/v1/bets")
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void postBets_ok_returnsPending() throws Exception {
        Bet b = Bet.builder().id(10L).userId("1").eventId("E").driverId("D").amount(new BigDecimal("10.00")).odds(3).status(BetStatus.PENDING).build();
        when(bettingService.placeBet(any(), any(), any(), any())).thenReturn(b);
        String body = om.writeValueAsString(new BetRequest("1", "E", "D", new BigDecimal("10.00")));
        mvc.perform(post("/api/v1/bets").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void postOutcome_conflict404OnDoubleProcessing() throws Exception {
        when(outcomeService.processOutcome(any(), any())).thenThrow(new IllegalStateException("Outcome already processed"));
        String body = om.writeValueAsString(new OutcomeRequest("D1"));
        mvc.perform(post("/api/v1/events/S1/outcome").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }
}
