package com.freshmart.order.state;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatusType;

/** Terminal cancelled state. No further transitions are allowed. */
public class CancelledState implements OrderState {

    @Override
    public void markOutForDelivery(Order order) {
        throw new IllegalStateException("Order " + order.getOrderId() + " has been Cancelled and cannot proceed.");
    }

    @Override
    public void markDelivered(Order order) {
        throw new IllegalStateException("Order " + order.getOrderId() + " has been Cancelled and cannot proceed.");
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order " + order.getOrderId() + " is already Cancelled.");
    }

    @Override
    public OrderStatusType getStatus() {
        return OrderStatusType.CANCELLED;
    }
}
