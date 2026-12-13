package com.freshmart.observer;

import com.freshmart.model.Order;
import com.freshmart.model.OrderStatusType;

/**
 * Observer pattern: implemented by anything that must be notified when an
 * order's status changes (placed, out for delivery, delivered, cancelled).
 */
public interface OrderObserver {
    void onOrderStatusChanged(Order order, OrderStatusType oldStatus, OrderStatusType newStatus);
}
