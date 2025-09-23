package com.example.ordermanagementdemo.service;

import com.example.ordermanagementdemo.dto.CreateOrderRequest;
import com.example.ordermanagementdemo.dto.OrderDto;
import com.example.ordermanagementdemo.dto.OrderItemDto;
import com.example.ordermanagementdemo.dto.OrderItemRequest;
import com.example.ordermanagementdemo.entity.Order;
import com.example.ordermanagementdemo.entity.OrderItem;
import com.example.ordermanagementdemo.entity.Product;
import com.example.ordermanagementdemo.enums.OrderStatus;
import com.example.ordermanagementdemo.exception.InsufficientStockException;
import com.example.ordermanagementdemo.exception.NotFoundException;
import com.example.ordermanagementdemo.repository.OrderRepository;
import com.example.ordermanagementdemo.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository; // Dependency on ProductRepository

    @Autowired
    public OrderService(OrderRepository orderRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    // Method to place a new order - Contains complex business logic and transaction
    @Transactional
    public OrderDto placeOrder(CreateOrderRequest request) {
        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING); // Initial status
        order.setTotalAmount(BigDecimal.ZERO); // Will calculate total later

        BigDecimal totalOrderAmount = BigDecimal.ZERO;

        // Process each item in the request
        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new NotFoundException("Product not found with ID: " + itemRequest.getProductId()));

            // Business Logic: Check Stock
            if (product.getStock() < itemRequest.getQuantity()) {
                throw new InsufficientStockException("Insufficient stock for product: " + product.getName() + ". Available: " + product.getStock() + ", Requested: " + itemRequest.getQuantity());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPriceAtOrder(product.getPrice()); // Capture price at time of order

            order.addItem(orderItem); // Link item to order (bi-directional)

            totalOrderAmount = totalOrderAmount.add(orderItem.getItemTotal());

            // Business Logic: Update Product Stock (decrease)
            product.setStock(product.getStock() - itemRequest.getQuantity());
            productRepository.save(product); // Save the updated product
        }

        order.setTotalAmount(totalOrderAmount);

        Order savedOrder = orderRepository.save(order); // Save the order (CascadeType.ALL saves items)

        return convertToDto(savedOrder); // Map and return the created order DTO
    }

    // Method to get an order by ID
    @Transactional(readOnly = true) // Read-only transaction is good practice
    public OrderDto getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found with ID: " + id));
        // Ensure items are loaded if using LAZY loading and accessing outside transaction/session
        // For this simple case with FetchType.LAZY and @Transactional, accessing order.getItems() works.
        return convertToDto(order);
    }

    // Method to get all orders (simplified, no pagination/sorting yet)
    @Transactional(readOnly = true)
    public List<OrderDto> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(this::convertToDto) // Map each order to DTO
                .collect(Collectors.toList());
    }

    // Method to cancel an order - Business logic for status check and stock restore
    @Transactional
    public OrderDto cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found with ID: " + id));

        // Business Logic: Check if cancellable
        if (order.getStatus() == OrderStatus.COMPLETED || order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order with ID " + id + " cannot be cancelled as its status is " + order.getStatus());
        }

        order.setStatus(OrderStatus.CANCELLED);

        // Business Logic: Restore Stock for each item
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct(); // Get the related product
            // Fetch product again within the transaction to ensure we have the latest state if necessary,
            // or assume the fetched item.getProduct() is managed and up-to-date.
            // For simplicity, assume item.getProduct() is sufficient here.
            product.setStock(product.getStock() + item.getQuantity());
            productRepository.save(product); // Save the updated product
        }

        Order cancelledOrder = orderRepository.save(order); // Save the cancelled order

        return convertToDto(cancelledOrder); // Map and return updated DTO
    }

    // Helper method to map Order entity to OrderDto
    private OrderDto convertToDto(Order order) {
        List<OrderItemDto> itemDtos = order.getItems().stream()
                .map(this::convertToItemDto) // Map each OrderItem to OrderItemDto
                .collect(Collectors.toList());

        return new OrderDto(
                order.getId(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount(),
                itemDtos // Include mapped items
        );
    }

    // Adding another Helper method to map Order entity to OrderDto
    private OrderDto convertToDtoAnotherDummy(Order order) {
        List<OrderItemDto> itemDtos = order.getItems().stream()
                .map(this::convertToItemDto) // Map each OrderItem to OrderItemDto
                .collect(Collectors.toList());

        return new OrderDto(
                order.getId(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount(),
                itemDtos // Include mapped items
        );
    }
    
    // Helper method to map OrderItem entity to OrderItemDto
    private OrderItemDto convertToItemDto(OrderItem item) {
        // Ensure product is loaded if needed for productName
        String productName = (item.getProduct() != null && item.getProduct().getName() != null)
                ? item.getProduct().getName() : "Unknown Product";

        return new OrderItemDto(
                item.getId(),
                item.getProduct() != null ? item.getProduct().getId() : null, // Include product ID
                productName,
                item.getQuantity(),
                item.getPriceAtOrder(),
                item.getItemTotal() // Use calculated transient method
        );
    }
}
