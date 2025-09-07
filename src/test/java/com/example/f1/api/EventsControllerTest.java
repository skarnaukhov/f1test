package com.example.f1.api;

import com.example.f1.provider.dto.ExternalSession;
import com.example.f1.provider.dto.Filters;
import com.example.f1.service.EventsService;
import com.example.f1.service.OutcomeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.assertThat;

@WebMvcTest(controllers = EventsController.class)
class EventsControllerTest {

    @Autowired MockMvc mvc;

    @MockBean EventsService eventsService;
    @MockBean
    OutcomeService outcomeService;

    @Test
    void list_translatesQueryParamsAndReturns200Json() throws Exception {
        ExternalSession s = new ExternalSession();
        s.setId("S1"); s.setSessionType("Race"); s.setYear(2023); s.setCountry("Italy"); s.setName("Monza GP");
        var market = List.of(new EventsService.DriverMarket("D1","Max",2));
        when(eventsService.listEvents(Map.of(Filters.YEAR,"2023")))
                .thenReturn(List.of(new EventsService.EventWithMarket(s, market)));

        var res = mvc.perform(get("/api/v1/events").param("year","2023").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn().getResponse().getContentAsString();
        assertThat(res).contains("Monza GP").contains("D1");
    }
}
