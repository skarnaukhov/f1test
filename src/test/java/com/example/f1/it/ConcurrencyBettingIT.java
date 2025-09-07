package com.example.f1.it;

import com.example.f1.domain.User;
import com.example.f1.repo.UserRepository;
import com.example.f1.service.BettingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ConcurrencyBettingIT {

    @Autowired BettingService bettingService;
    @Autowired UserRepository userRepository;

    @BeforeEach
    void init() {
        userRepository.deleteAll();
        userRepository.save(User.builder().id("1").balance(new BigDecimal("20.00")).build());
    }

    @Test
    void twoParallelBetsSerializeOnPessimisticLock() throws Exception {
        var ex = Executors.newFixedThreadPool(2);
        Callable<Boolean> c1 = () -> tryPlace(new BigDecimal("15.00"));
        Callable<Boolean> c2 = () -> tryPlace(new BigDecimal("15.00"));

        var f1 = ex.submit(c1);
        var f2 = ex.submit(c2);
        boolean r1 = f1.get();
        boolean r2 = f2.get();

        var u = userRepository.findById("1").orElseThrow();
        assertThat(r1 ^ r2).isTrue();
        assertThat(u.getBalance().compareTo(BigDecimal.ZERO)).isGreaterThanOrEqualTo(0);
        ex.shutdown();
    }

    private boolean tryPlace(BigDecimal amount) {
        try {
            bettingService.placeBet("1", "E", "D", amount);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
