package com.example.f1.api;

import com.example.f1.repo.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UsersBalanceAutoCreateIT {

    @Autowired MockMvc mvc;
    @Autowired UserRepository repo;

    @BeforeEach
    void clean() { repo.deleteAll(); }

    @Test
    void twoSequentialBalanceCalls_doNotDuplicateUser() throws Exception {
        mvc.perform(get("/api/v1/users/1/balance")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/users/1/balance")).andExpect(status().isOk());
        assertThat(repo.count()).isEqualTo(1);
        assertThat(repo.findById("1")).isPresent();
    }
}
