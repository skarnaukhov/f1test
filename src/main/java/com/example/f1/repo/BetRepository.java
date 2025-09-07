package com.example.f1.repo;

import com.example.f1.domain.Bet;
import com.example.f1.domain.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BetRepository extends JpaRepository<Bet, Long> {
    List<Bet> findByEventId(String eventId);
    List<Bet> findByEventIdAndStatus(String eventId, BetStatus status);
}
