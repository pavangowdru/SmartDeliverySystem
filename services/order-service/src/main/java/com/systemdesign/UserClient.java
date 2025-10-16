package com.systemdesign;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "user-service")
public interface UserClient {

    @GetMapping("/user/{id}")
    @CircuitBreaker(name = "userService", fallbackMethod = "getUserFallback")
    UserDTO getUserById(@PathVariable Long id);

    default UserDTO getUserFallback(Long userId, Throwable t) {
        System.out.println("🔥 USER SERVICE FALLBACK TRIGGERED for userId: " + userId);
        System.out.println("🔥 Error: " + t.getMessage());
        UserDTO dummy = new UserDTO();
        dummy.setId(userId);
        dummy.setName("Unknown User (Fallback)");
        dummy.setEmail("unavailable@system.com");
        return dummy;
    }

}
