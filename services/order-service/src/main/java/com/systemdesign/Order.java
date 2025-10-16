package com.systemdesign;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "orders") // Use "orders" instead of "order" to avoid SQL reserved keyword
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private Long restaurantId;
    private String itemName;
    private int quantity;
    private String status;
}
