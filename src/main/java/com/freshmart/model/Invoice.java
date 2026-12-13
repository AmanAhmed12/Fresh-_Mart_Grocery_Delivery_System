package com.freshmart.model;

import java.util.Collections;
import java.util.List;

/**
 * Detailed invoice for an order: customer details, product details,
 * per-category breakdown (Assumption A1) and grand totals - product total,
 * discount applied, delivery fee, tax added, final payable amount.
 */
public class Invoice {

    public static class CategoryBreakdown {
        private final Category category;
        private final double subtotal;
        private final double discountAmount;
        private final double deliveryFee;
        private final double taxAmount;
        private final double categoryFinalAmount;

        public CategoryBreakdown(Category category, double subtotal, double discountAmount,
                                  double deliveryFee, double taxAmount, double categoryFinalAmount) {
            this.category = category;
            this.subtotal = subtotal;
            this.discountAmount = discountAmount;
            this.deliveryFee = deliveryFee;
            this.taxAmount = taxAmount;
            this.categoryFinalAmount = categoryFinalAmount;
        }

        public Category getCategory() {
            return category;
        }

        public double getSubtotal() {
            return subtotal;
        }

        public double getDiscountAmount() {
            return discountAmount;
        }

        public double getDeliveryFee() {
            return deliveryFee;
        }

        public double getTaxAmount() {
            return taxAmount;
        }

        public double getCategoryFinalAmount() {
            return categoryFinalAmount;
        }
    }

    private final String invoiceId;
    private final Order order;
    private final List<CategoryBreakdown> categoryBreakdowns;
    private final double productTotal;
    private final double totalDiscount;
    private final double totalDeliveryFee;
    private final double totalTax;
    private final double finalPayableAmount;

    public Invoice(String invoiceId, Order order, List<CategoryBreakdown> categoryBreakdowns,
                    double productTotal, double totalDiscount, double totalDeliveryFee,
                    double totalTax, double finalPayableAmount) {
        this.invoiceId = invoiceId;
        this.order = order;
        this.categoryBreakdowns = Collections.unmodifiableList(categoryBreakdowns);
        this.productTotal = productTotal;
        this.totalDiscount = totalDiscount;
        this.totalDeliveryFee = totalDeliveryFee;
        this.totalTax = totalTax;
        this.finalPayableAmount = finalPayableAmount;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public Order getOrder() {
        return order;
    }

    public List<CategoryBreakdown> getCategoryBreakdowns() {
        return categoryBreakdowns;
    }

    public double getProductTotal() {
        return productTotal;
    }

    public double getTotalDiscount() {
        return totalDiscount;
    }

    public double getTotalDeliveryFee() {
        return totalDeliveryFee;
    }

    public double getTotalTax() {
        return totalTax;
    }

    public double getFinalPayableAmount() {
        return finalPayableAmount;
    }
}
