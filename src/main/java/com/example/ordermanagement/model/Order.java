package com.example.ordermanagement.model;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class Order {

    private String orderId;
    private String customerName;
    private Double amount;
    private OrderStatus status;
//getter and seeters 
    public static Order createNew(String customerName, Double amount) {
        Order order = new Order();
        order.orderId = UUID.randomUUID().toString();
        order.customerName = customerName;
        order.amount = amount;
        order.status = OrderStatus.NEW;
        return order;
    }

    public void changeStatus(OrderStatus newStatus) {
        this.status = newStatus;
    }
}