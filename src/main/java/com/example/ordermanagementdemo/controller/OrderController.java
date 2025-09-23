package com.example.ordermanagementdemo.controller;

import com.example.ordermanagementdemo.dto.CreateOrderRequest;
import com.example.ordermanagementdemo.dto.OrderDto;
import com.example.ordermanagementdemo.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders") // Base path for order endpoints
public class OrderController {

    private final OrderService orderService; // Dependency

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /api/orders
    @PostMapping
    public ResponseEntity<OrderDto> placeOrder(@Valid @RequestBody CreateOrderRequest request) { // @Valid on complex DTO
        OrderDto createdOrder = orderService.placeOrder(request); // Call service method with complex logic
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder); // Return 201 CREATED
    }

    // GET /api/orders/{id}
    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long id) {
        OrderDto order = orderService.getOrderById(id); // Call service method (handles NotFoundException)
        return ResponseEntity.ok(order); // Return 200 OK
    }

    // GET /api/orders
    @GetMapping
    public ResponseEntity<List<OrderDto>> getAllOrders() { // Returns a List of complex DTOs
        List<OrderDto> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders); // Return 200 OK
    }

    // PUT /api/orders/{id}/cancel - Custom action endpoint
    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderDto> cancelOrder(@PathVariable Long id) { // Method with business logic and state change
        OrderDto cancelledOrder = orderService.cancelOrder(id); // Call service method
        return ResponseEntity.ok(cancelledOrder); // Return 200 OK with updated order
    }

    // Note: Standard PUT/DELETE for full order modification/deletion might be complex
    // given the business logic and relationships, so we omit them for this focused sample.
    // The 'cancel' endpoint demonstrates a state transition with associated logic.
}