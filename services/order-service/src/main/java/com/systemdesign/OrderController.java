package com.systemdesign;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {
    @Autowired private OrderService orderService;

    @GetMapping
    public ResponseEntity<String> getOrders() {
        return ResponseEntity.ok("Working");
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(@RequestParam Long userId,
                                            @RequestParam Long restaurantId,
                                            @RequestParam String item,
                                            @RequestParam int qty) {
        Order order = orderService.placeOrder(userId,restaurantId,item,qty);
        return ResponseEntity.ok(order);
    }

}
