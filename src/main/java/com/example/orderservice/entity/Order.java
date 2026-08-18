package com.example.orderservice.entity;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Order {
    private Long orderId;
    private Long userId;
    private String product;
    private double amount;
}
