package com.freshmart.pricing.decorator;

import java.util.Locale;

/**
 * Decorator step 4: adds tax according to the product's category. Tax is
 * calculated on the taxable base supplied by the caller (product total
 * after discount, per Assumption A4) rather than on the delivery-inclusive
 * running total.
 */
public class TaxDecorator implements BillComponent {

    private final BillComponent wrapped;
    private final double taxRate;
    private final double taxAmount;

    public TaxDecorator(BillComponent wrapped, double taxRate, double taxableBase) {
        this.wrapped = wrapped;
        this.taxRate = taxRate;
        this.taxAmount = taxableBase * taxRate;
    }

    @Override
    public double getAmount() {
        return wrapped.getAmount() + taxAmount;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + System.lineSeparator()
                + String.format(Locale.US, "Tax (%.0f%%): +LKR %,.2f", taxRate * 100, taxAmount)
                + System.lineSeparator()
                + String.format(Locale.US, "Final Payable Amount: LKR %,.2f", getAmount());
    }
}
