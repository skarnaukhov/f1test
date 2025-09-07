package com.example.f1.service;

import com.example.f1.provider.F1Provider;
import com.example.f1.provider.dto.ExternalDriver;
import com.example.f1.provider.dto.ExternalSession;
import com.example.f1.provider.dto.Filters;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class EventsServiceTest {

    @Test
    void listEvents_joinsDriversByYear_buildsMarkets() {
        F1Provider provider = mock(F1Provider.class);
        OddsService odds = new OddsService();
        EventsService service = new EventsService(provider, odds);

        ExternalSession s = new ExternalSession();
        s.setId("S1");
        s.setSessionType("Race");
        s.setYear(2023);
        when(provider.listSessions(Map.of(Filters.YEAR,"2023"))).thenReturn(List.of(s));
        when(provider.listDriversForYear(2023)).thenReturn(List.of(
                ExternalDriver.builder().id("D1").fullName("Max").build(),
                ExternalDriver.builder().id("D2").fullName("Charles").build()
        ));

        var res = service.listEvents(Map.of(Filters.YEAR,"2023"));
        assertThat(res).hasSize(1);
        assertThat(res.get(0).market()).hasSize(2);
        assertThat(res.get(0).market().get(0).odds()).isBetween(2,4);
    }

    @Test
    void listEvents_emptySessions_returnsEmptyList() {
        F1Provider provider = mock(F1Provider.class);
        EventsService service = new EventsService(provider, new OddsService());
        when(provider.listSessions(Map.of())).thenReturn(List.of());
        assertThat(service.listEvents(Map.of())).isEmpty();
    }
}
