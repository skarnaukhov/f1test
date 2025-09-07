package com.example.f1.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RestExceptionHandlerTest {

    @Autowired MockMvc mvc;

    @Test
    void invalidBetRequestReturns400() throws Exception {
        String json = "{\"userId\":1,\"eventId\":\"\",\"driverId\":\"D\",\"amount\":0}";
        mvc.perform(post("/api/v1/bets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("validation"));
    }
}
