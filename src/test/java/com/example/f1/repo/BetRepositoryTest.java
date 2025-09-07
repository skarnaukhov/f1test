package com.example.f1.repo;

import com.example.f1.domain.Bet;
import com.example.f1.domain.BetStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class BetRepositoryTest {

    @Autowired BetRepository repo;

    @Test
    void filtersByEventAndStatus() {
        repo.save(Bet.builder().userId("1").eventId("E1").driverId("D1").amount(new BigDecimal("5.00")).odds(2).status(BetStatus.PENDING).createdAt(OffsetDateTime.now()).build());
        repo.save(Bet.builder().userId("1").eventId("E1").driverId("D2").amount(new BigDecimal("5.00")).odds(2).status(BetStatus.WON).createdAt(OffsetDateTime.now()).build());
        repo.save(Bet.builder().userId("1").eventId("E2").driverId("D1").amount(new BigDecimal("5.00")).odds(2).status(BetStatus.PENDING).createdAt(OffsetDateTime.now()).build());

        List<Bet> e1 = repo.findByEventId("E1");
        assertThat(e1).hasSize(2);

        List<Bet> e1won = repo.findByEventIdAndStatus("E1", BetStatus.WON);
        assertThat(e1won).hasSize(1);
    }
}
