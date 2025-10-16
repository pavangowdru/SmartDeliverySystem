package com.systemdesign;

import com.systemdesign.DTO.OrderEvent;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    @Autowired
    private KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @Autowired private OrderRepository repo;
    @Autowired private UserClient userClient;
    @Autowired private RestaurantClient restaurantClient;

    //@CircuitBreaker(name="user-service", fallbackMethod = "userFallback")
    @Retry(name="user-service")
    public UserDTO getUser(Long userId) {
        return userClient.getUserById(userId);
    }

    //@CircuitBreaker(name="restaurant-service", fallbackMethod = "restaurantFallback")
    @Retry(name="restaurant-service")
    public RestaurantDTO getRestaurant(Long id) {
        return restaurantClient.getRestaurantById(id);
    }

    public Order placeOrder(Long userId, Long restaurantId, String item, int qty) {

        UserDTO user = getUser(userId);
        if (user == null ) {
            throw new RuntimeException("User not found");
        }

        RestaurantDTO restaurant = getRestaurant(restaurantId);
        if(restaurant == null) {
            throw new RuntimeException("Restaurant not found");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setRestaurantId(restaurantId);
        order.setItemName(item);
        order.setQuantity(qty);
        order.setStatus("PLACED");

        //Calling Payment service by aync via kafka
        placeOrder(order);

        //
        return repo.save(order);
    }

    public Order placeOrder(Order order) {
        // save order in DB
        order.setStatus("PENDING_PAYMENT");
        Order savedOrder = repo.save(order);

        // send event to Kafka
        OrderEvent event = new OrderEvent();
        event.setOrderId(savedOrder.getId());
        event.setUserId(savedOrder.getUserId());
        event.setAmount(200.0); // assume fixed
        event.setStatus("CREATED");

        kafkaTemplate.send("order-created", event);
        return savedOrder;
    }
}
