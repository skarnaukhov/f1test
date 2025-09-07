package com.example.f1.service;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class OddsServiceTest {
    @Test
    void deterministicOddsAreInRange() {
        OddsService s = new OddsService();
        int o = s.oddsFor("event-1", "drv-1");
        assertThat(o).isBetween(2, 4);
        assertThat(s.oddsFor("event-1", "drv-1")).isEqualTo(o);
        assertThat(s.oddsFor("event-1", "drv-2")).isNotEqualTo(o);
    }

    @Test
    void sameInputsProduceSameOdds() {
        OddsService s = new OddsService();
        assertThat(s.oddsFor("E", "D")).isEqualTo(s.oddsFor("E", "D"));
    }

    @Test
    void differentDriversProduceDifferentOddsForSameEvent() {
        OddsService s = new OddsService();
        int d1 = s.oddsFor("E", "D1");
        int d2 = s.oddsFor("E", "D2");
        assertThat(d1).isNotEqualTo(d2);
    }
}
