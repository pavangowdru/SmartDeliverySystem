package com.systemdesign;

import com.systemdesign.DTO.OrderEvent;
import com.systemdesign.DTO.PaymentEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderListener {

    @Autowired
    private KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @KafkaListener(topics = "order-created", groupId = "payment-group")
    public void processOrder(OrderEvent event) {
        System.out.println("Received OrderEvent: " + event);

        PaymentEvent paymentEvent = new PaymentEvent();
        paymentEvent.setOrderId(event.getOrderId());

        try {
            // mock payment processing
            Thread.sleep(2000);
            paymentEvent.setPaymentStatus("SUCCESS");
            System.out.println("✅ Payment successful for order: " + event.getOrderId());
        } catch (Exception e) {
            paymentEvent.setPaymentStatus("FAILED");
        }

        kafkaTemplate.send("payment-completed", paymentEvent);
    }
}

