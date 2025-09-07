package com.example.f1.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "event_outcomes", uniqueConstraints = @UniqueConstraint(columnNames = "eventId"))
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
public class EventOutcome {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String winnerDriverId;

    @Column(nullable = false)
    private OffsetDateTime processedAt;
}
