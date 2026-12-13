package com.freshmart.order.state;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatusType;

/** Terminal successful state. No further transitions are allowed. */
public class DeliveredState implements OrderState {

    @Override
    public void markOutForDelivery(Order order) {
        throw new IllegalStateException("Order " + order.getOrderId() + " has already been Delivered.");
    }

    @Override
    public void markDelivered(Order order) {
        throw new IllegalStateException("Order " + order.getOrderId() + " has already been Delivered.");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order " + order.getOrderId() + " has already been Delivered and cannot be cancelled.");
    }

    @Override
    public OrderStatusType getStatus() {
        return OrderStatusType.DELIVERED;
    }
}
