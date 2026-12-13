package com.freshmart.pricing.decorator;

import java.util.Locale;

/** Base (undecorated) bill component: step 1 of the final bill calculation. */
public class ProductTotalComponent implements BillComponent {

    private final double productTotal;

    public ProductTotalComponent(double productTotal) {
        this.productTotal = productTotal;
    }

    @Override
    public double getAmount() {
        return productTotal;
    }

    @Override
    public String getDescription() {
        return String.format(Locale.US, "Product Total: LKR %,.2f", productTotal);
    }
}
