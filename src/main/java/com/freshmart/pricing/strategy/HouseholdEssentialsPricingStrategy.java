package com.freshmart.pricing.strategy;

/** Table 1 row: Household Essentials - delivery fee 500, min order 4,000, discount 10%, tax 10%. */
public class HouseholdEssentialsPricingStrategy implements PricingStrategy {

    @Override
    public double getDeliveryFee() {
        return 500.0;
    }

    @Override
    public double getMinimumOrderValue() {
        return 4000.0;
    }

    @Override
    public double getDiscountRate() {
        return 0.10;
    }

    @Override
    public double getTaxRate() {
        return 0.10;
    }
}
