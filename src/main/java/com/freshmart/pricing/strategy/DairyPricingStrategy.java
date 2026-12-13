package com.freshmart.pricing.strategy;

/** Table 1 row: Dairy - delivery fee 400, min order 3,000, discount 8%, tax 8%. */
public class DairyPricingStrategy implements PricingStrategy {

    @Override
    public double getDeliveryFee() {
        return 400.0;
    }

    @Override
    public double getMinimumOrderValue() {
        return 3000.0;
    }

    @Override
    public double getDiscountRate() {
        return 0.08;
    }

    @Override
    public double getTaxRate() {
        return 0.08;
    }
}
