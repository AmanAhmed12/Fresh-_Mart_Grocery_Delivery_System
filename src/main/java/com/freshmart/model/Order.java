package com.freshmart.model;

import com.freshmart.observer.OrderObserver;
import com.freshmart.order.state.OrderState;
import com.freshmart.order.state.PlacedState;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A delivery order. Lifecycle is driven by the State pattern ({@link OrderState})
 * and status changes are broadcast via the Observer pattern to every
 * registered {@link OrderObserver} (normally the owning customer).
 */
public class Order {

    private final String orderId;
    private final Customer customer;
    private final List<OrderItem> items;
    private final LocalDate deliveryDate;
    private final TimeSlot deliveryTimeSlot;
    private final LocalDateTime placedAt;

    private OrderState state;
    private final List<OrderObserver> observers = new ArrayList<>();

    public Order(String orderId, Customer customer, List<OrderItem> items,
                 LocalDate deliveryDate, TimeSlot deliveryTimeSlot) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.deliveryDate = deliveryDate;
        this.deliveryTimeSlot = deliveryTimeSlot;
        this.placedAt = LocalDateTime.now();
        this.state = new PlacedState();

        registerObserver(customer);
        notifyObservers(null, state.getStatus());
    }

    public void registerObserver(OrderObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(OrderObserver observer) {
        observers.remove(observer);
    }

    /** Called by OrderState implementations to perform the transition and notify observers. */
    public void changeState(OrderState newState) {
        OrderStatusType oldStatus = this.state.getStatus();
        this.state = newState;
        notifyObservers(oldStatus, newState.getStatus());
    }

    private void notifyObservers(OrderStatusType oldStatus, OrderStatusType newStatus) {
        for (OrderObserver observer : observers) {
            observer.onOrderStatusChanged(this, oldStatus, newStatus);
        }
    }

    public void markOutForDelivery() {
        state.markOutForDelivery(this);
    }

    public void markDelivered() {
        state.markDelivered(this);
    }

    public void cancel() {
        state.cancel(this);
    }

    public boolean isCancellable() {
        return state.getStatus() == OrderStatusType.PLACED;
    }

    public OrderStatusType getStatus() {
        return state.getStatus();
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public TimeSlot getDeliveryTimeSlot() {
        return deliveryTimeSlot;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    public double getProductTotal() {
        return items.stream().mapToDouble(OrderItem::lineTotal).sum();
    }

    @Override
    public String toString() {
        return orderId + " [" + getStatus() + "]";
    }
}
