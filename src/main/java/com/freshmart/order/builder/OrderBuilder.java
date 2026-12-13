package com.freshmart.order.builder;

import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.model.TimeSlot;
import com.freshmart.pricing.strategy.PricingStrategy;
import com.freshmart.pricing.strategy.PricingStrategyFactory;
import com.freshmart.util.IdGenerator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Builder pattern: constructs a delivery Order step by step (customer,
 * selected products and quantities, delivery date, delivery time slot),
 * validating every order rule before the Order object is actually created.
 */
public class OrderBuilder {

    private Customer customer;
    private final Map<Product, Integer> productQuantities = new LinkedHashMap<>();
    private LocalDate deliveryDate;
    private TimeSlot timeSlot;

    public OrderBuilder forCustomer(Customer customer) {
        this.customer = customer;
        return this;
    }

    public OrderBuilder addProduct(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive.");
        }
        productQuantities.merge(product, quantity, Integer::sum);
        return this;
    }

    public OrderBuilder withDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public OrderBuilder withTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
        return this;
    }

    public Map<Product, Integer> getCart() {
        return new LinkedHashMap<>(productQuantities);
    }

    /**
     * Validates all business rules and, if they all pass, constructs the
     * Order (initial state: Placed) and registers the customer as an observer.
     */
    public Order build() {
        List<String> errors = new ArrayList<>();

        if (customer == null) {
            errors.add("Customer is required.");
        }
        if (productQuantities.isEmpty()) {
            errors.add("Order must contain at least one product.");
        }
        if (deliveryDate == null) {
            errors.add("Delivery date is required.");
        } else if (!deliveryDate.isAfter(LocalDate.now())) {
            errors.add("Same-day or past-date delivery is not allowed; choose a future delivery date.");
        }
        if (timeSlot == null) {
            errors.add("Delivery time slot is required.");
        }

        for (Product product : productQuantities.keySet()) {
            if (product.getStockStatus() != StockStatus.IN_STOCK) {
                errors.add("Product '" + product.getName() + "' (" + product.getProductId()
                        + ") is not In Stock (" + product.getStockStatus() + ").");
            }
        }

        Map<Category, Double> subtotalsByCategory = new LinkedHashMap<>();
        for (Map.Entry<Product, Integer> entry : productQuantities.entrySet()) {
            Category category = entry.getKey().getCategory();
            double lineTotal = entry.getKey().getUnitPrice() * entry.getValue();
            subtotalsByCategory.merge(category, lineTotal, Double::sum);
        }
        for (Map.Entry<Category, Double> entry : subtotalsByCategory.entrySet()) {
            PricingStrategy strategy = PricingStrategyFactory.forCategory(entry.getKey());
            if (entry.getValue() < strategy.getMinimumOrderValue()) {
                errors.add(String.format(
                        "%s items total LKR %.2f, which is below the minimum order value of LKR %.2f for this category.",
                        entry.getKey(), entry.getValue(), strategy.getMinimumOrderValue()));
            }
        }

        if (!errors.isEmpty()) {
            throw new OrderValidationException(errors);
        }

        List<OrderItem> items = new ArrayList<>();
        for (Map.Entry<Product, Integer> entry : productQuantities.entrySet()) {
            items.add(new OrderItem(entry.getKey(), entry.getValue()));
        }

        Order order = new Order(IdGenerator.nextOrderId(), customer, items, deliveryDate, timeSlot);
        customer.addOrder(order);
        return order;
    }
}
