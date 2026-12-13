package com.freshmart.pricing.decorator;

import java.util.Locale;

/** Decorator step 3: adds the category's flat delivery fee. */
public class DeliveryFeeDecorator implements BillComponent {

    private final BillComponent wrapped;
    private final double deliveryFee;

    public DeliveryFeeDecorator(BillComponent wrapped, double deliveryFee) {
        this.wrapped = wrapped;
        this.deliveryFee = deliveryFee;
    }

    @Override
    public double getAmount() {
        return wrapped.getAmount() + deliveryFee;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + System.lineSeparator()
                + String.format(Locale.US, "Delivery Fee: +LKR %,.2f", deliveryFee);
    }
}
