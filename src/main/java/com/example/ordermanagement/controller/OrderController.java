package com.example.ordermanagement.controller;

import com.example.ordermanagement.dto.OrderCreateRequest;
import com.example.ordermanagement.dto.OrderResponse;
import com.example.ordermanagement.dto.OrderStatusUpdateRequest;
import com.example.ordermanagement.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody OrderCreateRequest request) {
        return OrderResponse.from(orderService.createOrder(request));
    }

    @GetMapping("/{orderId}")
    public OrderResponse getById(@PathVariable String orderId) {
        return OrderResponse.from(orderService.getOrderById(orderId));
    }

    @PutMapping("/{orderId}/status")
    public OrderResponse updateStatus(
            @PathVariable String orderId,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        return OrderResponse.from(
                orderService.updateStatus(orderId, request.getStatus())
        );
    }

    @GetMapping
    public List<OrderResponse> getAll() {
        return orderService.getAllOrders().stream()
                .map(OrderResponse::from)
                .toList();
    }
}