package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.OrderCreateRequest;
import com.example.ordermanagement.exception.InvalidOrderException;
import com.example.ordermanagement.exception.OrderNotFoundException;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.OrderStatus;
import com.example.ordermanagement.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    private final OrderRepository repository;

    private static final Map<OrderStatus, OrderStatus> ALLOWED_TRANSITIONS = Map.of(
            OrderStatus.NEW,       OrderStatus.PROCESSING,
            OrderStatus.PROCESSING, OrderStatus.COMPLETED
    );

    public OrderService(OrderRepository repository) {
        this.repository = repository;
    }

    public Order createOrder(OrderCreateRequest request) {
        Order order = Order.createNew(request.getCustomerName(), request.getAmount());
        return repository.save(order);
    }

    public Order getOrderById(String orderId) {
        return repository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
    }

    public Order updateStatus(String orderId, OrderStatus newStatus) {
        Order order = getOrderById(orderId);

        OrderStatus current = order.getStatus();

        if (current == OrderStatus.COMPLETED) {
            throw new InvalidOrderException("Cannot update status of completed order");
        }

        OrderStatus allowedNext = ALLOWED_TRANSITIONS.get(current);
        if (allowedNext == null || allowedNext != newStatus) {
            throw new InvalidOrderException("Invalid transition from " + current + " to " + newStatus);
        }

        order.changeStatus(newStatus);
        repository.save(order);
        return order;
    }

    public List<Order> getAllOrders() {
        return repository.findAll();
    }
}