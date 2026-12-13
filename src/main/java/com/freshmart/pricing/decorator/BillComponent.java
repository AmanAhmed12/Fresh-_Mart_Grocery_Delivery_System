package com.freshmart.pricing.decorator;

/**
 * Decorator pattern component: represents a running bill amount, built up
 * layer by layer (product total -> discount -> delivery fee -> tax).
 */
public interface BillComponent {

    double getAmount();

    String getDescription();
}
