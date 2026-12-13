package com.freshmart.model;

/**
 * Display label for the current State pattern state of an Order.
 * The live lifecycle/behaviour is driven by {@code com.freshmart.order.state.OrderState}
 * implementations; this enum is only a status label used for display and comparisons.
 */
public enum OrderStatusType {
    PLACED("Placed"),
    OUT_FOR_DELIVERY("Out for Delivery"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled");

    private final String displayName;

    OrderStatusType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
