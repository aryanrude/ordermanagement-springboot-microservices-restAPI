package com.example.ordermanagement.dto;

import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.OrderStatus;
import lombok.Data;

@Data
public class OrderResponse {

    private String orderId;
    private String customerName;
    private Double amount;
    private OrderStatus status;

    public static OrderResponse from(Order order) {
        OrderResponse dto = new OrderResponse();
        dto.orderId = order.getOrderId();
        dto.customerName = order.getCustomerName();
        dto.amount = order.getAmount();
        dto.status = order.getStatus();
        return dto;
    }
}