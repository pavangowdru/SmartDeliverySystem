package com.systemdesign;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "restaurant-service")
public interface RestaurantClient {

    @GetMapping("/restaurants/{id}")
    @CircuitBreaker(name = "restaurantService", fallbackMethod = "restaurantFallback")
    RestaurantDTO getRestaurantById(@PathVariable Long id);

    default RestaurantDTO restaurantFallback(Long restaurantId, Throwable t) {
        System.out.println("🔥 RESTAURANT SERVICE FALLBACK TRIGGERED for restaurantId: " + restaurantId);
        System.out.println("🔥 Error: " + t.getMessage());
        RestaurantDTO dummy = new RestaurantDTO();
        dummy.setId(restaurantId);
        dummy.setName("Fallback Restaurant");
        dummy.setLocation("N/A");
        return dummy;
    }
}
