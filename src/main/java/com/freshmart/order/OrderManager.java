package com.freshmart.order;

import com.freshmart.model.Order;
import com.freshmart.order.builder.OrderBuilder;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** Keeps the master registry of all orders placed in the system and drives lifecycle transitions. */
public class OrderManager {

    private final Map<String, Order> orders = new LinkedHashMap<>();

    public Order placeOrder(OrderBuilder builder) {
        Order order = builder.build();
        orders.put(order.getOrderId(), order);
        return order;
    }

    public void advanceToOutForDelivery(Order order) {
        order.markOutForDelivery();
    }

    public void markDelivered(Order order) {
        order.markDelivered();
    }

    public void cancelOrder(Order order) {
        order.cancel();
    }

    public Collection<Order> getAllOrders() {
        return orders.values();
    }
}
