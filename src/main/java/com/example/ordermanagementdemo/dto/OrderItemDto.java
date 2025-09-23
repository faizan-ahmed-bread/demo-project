package com.example.ordermanagementdemo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

// DTO for a single item within the OrderDto response
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDto {
    private Long orderItemId; // ID of the order item itself
    private Long productId;
    private String productName; // Include product name for easier display
    private int quantity;
    private BigDecimal priceAtOrder; // Price per unit when ordered
    private BigDecimal itemTotal; // Calculated total for this line item
}