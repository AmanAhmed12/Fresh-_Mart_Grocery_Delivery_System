package com.freshmart.order.state;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatusType;

/**
 * State pattern: represents one stage of the order lifecycle and controls
 * which transitions are legal from that stage.
 */
public interface OrderState {

    void markOutForDelivery(Order order);

    void markDelivered(Order order);

    void cancel(Order order);

    OrderStatusType getStatus();
}
