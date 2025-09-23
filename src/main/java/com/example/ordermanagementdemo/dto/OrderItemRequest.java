package com.example.ordermanagementdemo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO for a single item within the CreateOrderRequest
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {

    @NotNull(message = "Product ID is required for an order item")
    private Long productId;

    @Positive(message = "Quantity must be positive")
    private int quantity;
}