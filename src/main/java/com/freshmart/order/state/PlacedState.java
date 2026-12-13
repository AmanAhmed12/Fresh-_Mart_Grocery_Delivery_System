package com.freshmart.order.state;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatusType;

/** Initial state. Can move forward to Out for Delivery, or be cancelled. */
public class PlacedState implements OrderState {

    @Override
    public void markOutForDelivery(Order order) {
        order.changeState(new OutForDeliveryState());
    }

    @Override
    public void markDelivered(Order order) {
        throw new IllegalStateException("Order " + order.getOrderId()
                + " must be marked Out for Delivery before it can be Delivered.");
    }

    @Override
    public void cancel(Order order) {
        order.changeState(new CancelledState());
    }

    @Override
    public OrderStatusType getStatus() {
        return OrderStatusType.PLACED;
    }
}
