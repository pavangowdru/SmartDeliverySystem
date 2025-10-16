package com.systemdesign;

import com.systemdesign.DTO.PaymentEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PaymentListener {

    @Autowired
    private OrderRepository repo;

    @KafkaListener(topics = "payment-completed", groupId = "order-group")
    public void updateOrder(PaymentEvent event) {
        System.out.println("Received PaymentEvent: " + event);
        Order order = repo.findById(event.getOrderId()).orElseThrow();
        order.setStatus(event.getPaymentStatus().equals("SUCCESS") ? "COMPLETED" : "FAILED");
        repo.save(order);
        System.out.println("Order " + event.getOrderId() + " updated with " + order.getStatus());
    }
}

