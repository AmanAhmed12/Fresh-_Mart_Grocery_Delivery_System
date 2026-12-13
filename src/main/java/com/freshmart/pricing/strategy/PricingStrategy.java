package com.freshmart.pricing.strategy;

/**
 * Strategy pattern: category-specific pricing rules from Table 1 of the brief
 * (delivery fee, minimum order value, discount rate, tax rate). Billing code
 * depends only on this interface, never on hard-coded category numbers, so a
 * new category or rate change requires only a new/edited strategy class.
 */
public interface PricingStrategy {

    double getDeliveryFee();

    double getMinimumOrderValue();

    double getDiscountRate();

    double getTaxRate();
}
