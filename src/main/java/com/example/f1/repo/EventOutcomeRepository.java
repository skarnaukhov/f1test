package com.example.f1.repo;

import com.example.f1.domain.EventOutcome;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EventOutcomeRepository extends JpaRepository<EventOutcome, Long> {
    Optional<EventOutcome> findByEventId(String eventId);
}
