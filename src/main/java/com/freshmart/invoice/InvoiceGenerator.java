package com.freshmart.invoice;

import com.freshmart.model.Category;
import com.freshmart.model.Invoice;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.pricing.decorator.BillComponent;
import com.freshmart.pricing.decorator.DeliveryFeeDecorator;
import com.freshmart.pricing.decorator.DiscountDecorator;
import com.freshmart.pricing.decorator.ProductTotalComponent;
import com.freshmart.pricing.decorator.TaxDecorator;
import com.freshmart.pricing.strategy.PricingStrategy;
import com.freshmart.pricing.strategy.PricingStrategyFactory;
import com.freshmart.util.IdGenerator;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Builds the final bill for an order by running the Decorator chain
 * (Product Total -> Discount -> Delivery Fee -> Tax) once per category group
 * present in the order (Assumption A1), using the category's Strategy for
 * its rates, then summing the per-category results into the invoice totals.
 */
public class InvoiceGenerator {

    private static final double DISCOUNT_ELIGIBILITY_THRESHOLD = 10_000.0;

    public Invoice generate(Order order) {
        Map<Category, List<OrderItem>> itemsByCategory = order.getItems().stream()
                .collect(Collectors.groupingBy(item -> item.getProduct().getCategory()));

        double orderProductTotal = order.getProductTotal();
        boolean discountEligible = orderProductTotal > DISCOUNT_ELIGIBILITY_THRESHOLD;

        List<Invoice.CategoryBreakdown> breakdowns = new ArrayList<>();
        double totalDiscount = 0.0;
        double totalDeliveryFee = 0.0;
        double totalTax = 0.0;
        double finalPayable = 0.0;

        for (Map.Entry<Category, List<OrderItem>> entry : itemsByCategory.entrySet()) {
            Category category = entry.getKey();
            double subtotal = entry.getValue().stream().mapToDouble(OrderItem::lineTotal).sum();
            PricingStrategy strategy = PricingStrategyFactory.forCategory(category);

            BillComponent base = new ProductTotalComponent(subtotal);
            DiscountDecorator discounted = new DiscountDecorator(base, strategy.getDiscountRate(), discountEligible);
            DeliveryFeeDecorator withDelivery = new DeliveryFeeDecorator(discounted, strategy.getDeliveryFee());
            TaxDecorator withTax = new TaxDecorator(withDelivery, strategy.getTaxRate(), discounted.getAmount());

            double categoryFinal = withTax.getAmount();

            breakdowns.add(new Invoice.CategoryBreakdown(category, subtotal, discounted.getDiscountAmount(),
                    strategy.getDeliveryFee(), withTax.getTaxAmount(), categoryFinal));

            totalDiscount += discounted.getDiscountAmount();
            totalDeliveryFee += strategy.getDeliveryFee();
            totalTax += withTax.getTaxAmount();
            finalPayable += categoryFinal;
        }

        return new Invoice(IdGenerator.nextInvoiceId(), order, breakdowns,
                orderProductTotal, totalDiscount, totalDeliveryFee, totalTax, finalPayable);
    }
}
