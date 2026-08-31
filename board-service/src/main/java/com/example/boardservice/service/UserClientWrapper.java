package com.example.boardservice.service;

import com.example.boardservice.client.UserClient;
import com.example.boardservice.dto.UserDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserClientWrapper {
    private final UserClient userClient;

    @CircuitBreaker(name = "user-service", fallbackMethod = "getUserFallback")
    public UserDto getUser(Long userId){
        return userClient.getUser(userId);
    }

    public UserDto getUserFallback(Long userId, Exception e){
        log.warn("user-service 호출 실패. userId={}, error={}", userId, e.getMessage());
        return userClient.getUser(userId, "알 수 없는 사용자", null, null);
    }
}
