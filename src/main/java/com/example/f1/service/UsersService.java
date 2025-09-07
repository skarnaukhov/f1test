package com.example.f1.service;

import com.example.f1.api.dto.BalanceResponse;
import com.example.f1.domain.User;
import com.example.f1.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class UsersService {

    private final UserRepository userRepository;
    //todo refactor to Money
    private static final BigDecimal defaultBalance = new BigDecimal("100.00");

    @Transactional(readOnly = true)
    public User getUserById(String userId) {
        return userRepository.findById(userId)
                .orElseGet(() -> {
                    log.error("User with id={} not found", userId);
                    throw new IllegalArgumentException("User not found" + userId);
                });
    }

    @Transactional(readOnly = true)
    public ResponseEntity<BalanceResponse> balance(String userId) {
        User u = getUserById(userId);
        return ResponseEntity.ok(new BalanceResponse(u.getId(), u.getBalance()));
    }

    @Transactional
    public void updateUser(User user) {
        log.debug("Updating user info {}", user);
        userRepository.save(user);
    }

    @Transactional
    public void createUser(String userId) {
        //todo allow admin to create users with initial balance in a separate flow
        User newUser = User.builder().id(userId).build();
        log.debug("Creating user info {}", newUser);
        userRepository.findByIdForUpdate(userId) .orElseGet(() -> {
            log.info("User not found. Creating new user with id={} and default balance={}", userId, defaultBalance);
            return userRepository.save(User.builder().id(userId).balance(defaultBalance).build());
        });
    }

    @Transactional
    public User findByIdForUpdate(String userId) {
        return userRepository.findByIdForUpdate(userId) .orElseGet(() -> {
            log.error("User with id={} not found", userId);
            throw new IllegalArgumentException("User not found" + userId);
        });
    }
}
