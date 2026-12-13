package com.freshmart.model;

import com.freshmart.observer.OrderObserver;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Customer account. Implements OrderObserver (Observer pattern) so that it is
 * automatically notified whenever an order it placed changes status.
 */
public class Customer implements OrderObserver {

    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String customerId;
    private final String nic;
    private String fullName;
    private String contactNumber;
    private String deliveryAddress;
    private String email;

    private final List<Order> orderHistory = new ArrayList<>();
    private final List<String> notifications = new ArrayList<>();

    public Customer(String customerId, String nic, String fullName, String contactNumber,
                     String deliveryAddress, String email) {
        this.customerId = customerId;
        this.nic = nic;
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.deliveryAddress = deliveryAddress;
        this.email = email;
    }

    public void addOrder(Order order) {
        orderHistory.add(order);
    }

    public List<Order> getOrderHistory() {
        return Collections.unmodifiableList(orderHistory);
    }

    public List<String> getNotifications() {
        return Collections.unmodifiableList(notifications);
    }

    @Override
    public void onOrderStatusChanged(Order order, OrderStatusType oldStatus, OrderStatusType newStatus) {
        String timestamp = LocalDateTime.now().format(TS_FORMAT);
        String message;
        if (oldStatus == null) {
            message = String.format("[%s] Dear %s, your order %s has been PLACED successfully.",
                    timestamp, fullName, order.getOrderId());
        } else {
            message = String.format("[%s] Dear %s, your order %s status changed: %s -> %s.",
                    timestamp, fullName, order.getOrderId(), oldStatus, newStatus);
        }
        notifications.add(message);
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getNic() {
        return nic;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return customerId + " - " + fullName + " (" + nic + ")";
    }
}
