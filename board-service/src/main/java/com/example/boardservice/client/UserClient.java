package com.example.boardservice.client;

import com.example.boardservice.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * OpenFeign이 사용자 서비스와 통신하기 위한 클라이언트 인터페이스
 * 자동으로 구현체를 생성해준다.
 */
@FeignClient(name = "user-service")
public interface UserClient {
    @GetMapping("/api/users/{id}")
    UserDto getUser(@PathVariable("id") Long id);
}
