package com.systemdesign.DTO;

import lombok.Data;

@Data
public class OrderEvent {
    private Long orderId;
    private Long userId;
    private Double amount;
    private String status;
}
