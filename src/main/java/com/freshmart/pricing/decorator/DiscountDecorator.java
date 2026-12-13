package com.freshmart.pricing.decorator;

import java.util.Locale;

/**
 * Decorator step 2: applies the category-specific discount to the wrapped
 * product total, before tax, only if the order is eligible (order product
 * total exceeds LKR 10,000).
 */
public class DiscountDecorator implements BillComponent {

    private final BillComponent wrapped;
    private final double discountRate;
    private final boolean eligible;
    private final double discountAmount;

    public DiscountDecorator(BillComponent wrapped, double discountRate, boolean eligible) {
        this.wrapped = wrapped;
        this.discountRate = discountRate;
        this.eligible = eligible;
        this.discountAmount = eligible ? wrapped.getAmount() * discountRate : 0.0;
    }

    @Override
    public double getAmount() {
        return wrapped.getAmount() - discountAmount;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public boolean isEligible() {
        return eligible;
    }

    @Override
    public String getDescription() {
        String line = eligible
                ? String.format(Locale.US, "Discount (%.0f%%, order exceeds LKR 10,000): -LKR %,.2f", discountRate * 100, discountAmount)
                : "Discount: Not eligible (order product total is LKR 10,000 or below)";
        return wrapped.getDescription() + System.lineSeparator() + line;
    }
}
