package com.freshmart.model;

/**
 * Delivery time slots. The case study does not specify exact slot times;
 * these representative fixed slots are a stated assumption (see report, Assumption A6).
 */
public enum TimeSlot {
    MORNING("Morning (8:00 AM - 11:00 AM)"),
    AFTERNOON("Afternoon (12:00 PM - 3:00 PM)"),
    EVENING("Evening (4:00 PM - 7:00 PM)");

    private final String label;

    TimeSlot(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
