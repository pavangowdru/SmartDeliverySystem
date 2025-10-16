package com.systemdesign.DTO;

import lombok.Data;

@Data
public class PaymentEvent {
    private Long orderId;
    private String paymentStatus; // SUCCESS or FAILED
}
