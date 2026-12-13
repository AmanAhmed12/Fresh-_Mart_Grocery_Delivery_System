package com.freshmart.order.state;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatusType;

/** Order is on its way. Cancellation is no longer allowed from this state onward. */
public class OutForDeliveryState implements OrderState {

    @Override
    public void markOutForDelivery(Order order) {
        throw new IllegalStateException("Order " + order.getOrderId() + " is already Out for Delivery.");
    }

    @Override
    public void markDelivered(Order order) {
        order.changeState(new DeliveredState());
    }

    @Override
    public void cancel(Order order) {
        throw new IllegalStateException("Order " + order.getOrderId()
                + " cannot be cancelled once it is Out for Delivery.");
    }

    @Override
    public OrderStatusType getStatus() {
        return OrderStatusType.OUT_FOR_DELIVERY;
    }
}
