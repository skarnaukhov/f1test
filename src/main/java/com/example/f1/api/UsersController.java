package com.example.f1.api;

import com.example.f1.api.dto.BalanceResponse;
import com.example.f1.service.UsersService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UsersController {

    private final UsersService usersService;

    @GetMapping("/{userId}/balance")
    public ResponseEntity<BalanceResponse> balance(@PathVariable String userId) {
        return usersService.balance(userId);
    }

    @PostMapping("/{userId}")
    public ResponseEntity<Void> createUser(@PathVariable String userId) {
        usersService.createUser(userId);
        return ResponseEntity.ok().build();
    }

}
