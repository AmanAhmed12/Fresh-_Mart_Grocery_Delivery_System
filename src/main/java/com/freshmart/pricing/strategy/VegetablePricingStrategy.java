package com.freshmart.pricing.strategy;

/** Table 1 row: Vegetables - delivery fee 300, min order 2,000, discount 5%, tax 5%. */
public class VegetablePricingStrategy implements PricingStrategy {

    @Override
    public double getDeliveryFee() {
        return 300.0;
    }

    @Override
    public double getMinimumOrderValue() {
        return 2000.0;
    }

    @Override
    public double getDiscountRate() {
        return 0.05;
    }

    @Override
    public double getTaxRate() {
        return 0.05;
    }
}
