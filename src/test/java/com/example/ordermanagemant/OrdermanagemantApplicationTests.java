package com.example.ordermanagemant;
import com.example.ordermanagement.service.*;
import com.example.ordermanagement.dto.OrderCreateRequest;
import com.example.ordermanagement.exception.InvalidOrderException;
import com.example.ordermanagement.exception.OrderNotFoundException;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.OrderStatus;
import com.example.ordermanagement.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

//mport org.springframework.boot.test.context.SpringBootTest;



class OrderServiceTest {

    private OrderService orderService;
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        // Real in-memory repository for each test
        orderRepository = new OrderRepository();
        orderService = new OrderService(orderRepository);
    }

    @Test
    void createOrder_shouldCreateOrderWithNewStatus() {
        // given
        OrderCreateRequest request = new OrderCreateRequest();
        request.setCustomerName("Aryan Singh");
        request.setAmount(1499.99);

        // when
        Order created = orderService.createOrder(request);

        // then
        assertNotNull(created.getOrderId());
        assertEquals("Aryan Singh", created.getCustomerName());
        assertEquals(1499.99, created.getAmount());
        assertEquals(OrderStatus.NEW, created.getStatus());
    }

    @Test
    void createOrder_shouldThrowException_whenAmountIsZero() {
        // given
        OrderCreateRequest request = new OrderCreateRequest();
        request.setCustomerName("Test User");
        request.setAmount(0.0);

        // when + then
        InvalidOrderException exception = assertThrows(
                InvalidOrderException.class,
                () -> orderService.createOrder(request)
        );

        assertTrue(exception.getMessage().contains("Amount must be greater than zero"));
    }

    @Test
    void updateStatus_shouldAllowNewToProcessing() {
        // given - create order first
        Order order = createTestOrder("John Doe", 999.0);
        String orderId = order.getOrderId();

        // when
        Order updated = orderService.updateStatus(orderId, OrderStatus.PROCESSING);

        // then
        assertEquals(OrderStatus.PROCESSING, updated.getStatus());
    }

    @Test
    void updateStatus_shouldAllowProcessingToCompleted() {
        // given
        Order order = createTestOrder("Jane Doe", 499.0);
        order.setStatus(OrderStatus.PROCESSING); // simulate previous step
        orderRepository.save(order);
        String orderId = order.getOrderId();

        // when
        Order updated = orderService.updateStatus(orderId, OrderStatus.COMPLETED);

        // then
        assertEquals(OrderStatus.COMPLETED, updated.getStatus());
    }

    @Test
    void updateStatus_shouldThrowException_whenInvalidTransition() {
        // given
        Order order = createTestOrder("Invalid Test", 100.0);
        String orderId = order.getOrderId();

        // when + then
        InvalidOrderException exception = assertThrows(
                InvalidOrderException.class,
                () -> orderService.updateStatus(orderId, OrderStatus.COMPLETED)
        );

        assertTrue(exception.getMessage().contains("Cannot transition from NEW to COMPLETED"));
    }

    @Test
    void updateStatus_shouldThrowException_whenOrderNotFound() {
        // when + then
        OrderNotFoundException exception = assertThrows(
                OrderNotFoundException.class,
                () -> orderService.updateStatus("non-existing-id", OrderStatus.PROCESSING)
        );

        assertEquals("Order not found: non-existing-id", exception.getMessage());
    }

    // Helper method to create test order
    private Order createTestOrder(String name, double amount) {
        OrderCreateRequest req = new OrderCreateRequest();
        req.setCustomerName(name);
        req.setAmount(amount);
        return orderService.createOrder(req);
    }
}