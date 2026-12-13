package com.freshmart.pricing.strategy;

/** Table 1 row: Fruits - delivery fee 350, min order 2,500, discount 5%, tax 5%. */
public class FruitPricingStrategy implements PricingStrategy {

    @Override
    public double getDeliveryFee() {
        return 350.0;
    }

    @Override
    public double getMinimumOrderValue() {
        return 2500.0;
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
