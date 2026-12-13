package com.freshmart;

import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatusType;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.model.TimeSlot;
import com.freshmart.order.builder.OrderBuilder;
import com.freshmart.order.builder.OrderValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class OrderBuilderTest {

    private Customer newCustomer() {
        return new Customer("C001", "NIC1", "Jane Doe", "0711234567", "123 Main St", "jane@example.com");
    }

    @Test
    void buildWithoutCustomerThrowsValidationException() {
        Product product = new Product("P001", "Carrot", Category.VEGETABLES, 2500, 50);
        OrderBuilder builder = new OrderBuilder()
                .addProduct(product, 1)
                .withDeliveryDate(LocalDate.now().plusDays(1))
                .withTimeSlot(TimeSlot.MORNING);

        OrderValidationException ex = assertThrows(OrderValidationException.class, builder::build);
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Customer is required")));
    }

    @Test
    void buildWithEmptyCartThrowsValidationException() {
        OrderBuilder builder = new OrderBuilder()
                .forCustomer(newCustomer())
                .withDeliveryDate(LocalDate.now().plusDays(1))
                .withTimeSlot(TimeSlot.MORNING);

        OrderValidationException ex = assertThrows(OrderValidationException.class, builder::build);
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("at least one product")));
    }

    @Test
    void buildWithSameDayOrPastDeliveryDateThrowsValidationException() {
        Product product = new Product("P001", "Carrot", Category.VEGETABLES, 2500, 50);
        OrderBuilder builder = new OrderBuilder()
                .forCustomer(newCustomer())
                .addProduct(product, 1)
                .withDeliveryDate(LocalDate.now())
                .withTimeSlot(TimeSlot.MORNING);

        OrderValidationException ex = assertThrows(OrderValidationException.class, builder::build);
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Same-day or past-date")));
    }

    @Test
    void buildWithoutTimeSlotThrowsValidationException() {
        Product product = new Product("P001", "Carrot", Category.VEGETABLES, 2500, 50);
        OrderBuilder builder = new OrderBuilder()
                .forCustomer(newCustomer())
                .addProduct(product, 1)
                .withDeliveryDate(LocalDate.now().plusDays(1));

        OrderValidationException ex = assertThrows(OrderValidationException.class, builder::build);
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("time slot is required")));
    }

    @Test
    void buildWithNonInStockProductThrowsValidationExceptionNamingProduct() {
        Product product = new Product("P001", "Cabbage", Category.VEGETABLES, 2500, 0);
        assertEquals(StockStatus.OUT_OF_STOCK, product.getStockStatus());

        OrderBuilder builder = new OrderBuilder()
                .forCustomer(newCustomer())
                .addProduct(product, 1)
                .withDeliveryDate(LocalDate.now().plusDays(1))
                .withTimeSlot(TimeSlot.MORNING);

        OrderValidationException ex = assertThrows(OrderValidationException.class, builder::build);
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Cabbage") && e.contains("not In Stock")));
    }

    @Test
    void buildBelowCategoryMinimumOrderValueThrowsValidationException() {
        Product product = new Product("P001", "Carrot", Category.VEGETABLES, 100, 50);
        OrderBuilder builder = new OrderBuilder()
                .forCustomer(newCustomer())
                .addProduct(product, 1)
                .withDeliveryDate(LocalDate.now().plusDays(1))
                .withTimeSlot(TimeSlot.MORNING);

        OrderValidationException ex = assertThrows(OrderValidationException.class, builder::build);
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("below the minimum order value")));
    }

    @Test
    void buildCollectsMultipleErrorsTogether() {
        OrderBuilder builder = new OrderBuilder();

        OrderValidationException ex = assertThrows(OrderValidationException.class, builder::build);
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Customer is required")));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("at least one product")));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("Delivery date is required")));
        assertTrue(ex.getErrors().stream().anyMatch(e -> e.contains("time slot is required")));
        assertEquals(4, ex.getErrors().size());
    }

    @Test
    void validBuildSucceedsAndRegistersOrderInCustomerHistory() {
        Customer customer = newCustomer();
        Product product = new Product("P001", "Carrot", Category.VEGETABLES, 2500, 50);

        OrderBuilder builder = new OrderBuilder()
                .forCustomer(customer)
                .addProduct(product, 1)
                .withDeliveryDate(LocalDate.now().plusDays(1))
                .withTimeSlot(TimeSlot.MORNING);

        Order order = builder.build();

        assertEquals(OrderStatusType.PLACED, order.getStatus());
        assertEquals(1, order.getItems().size());
        assertEquals(1, customer.getOrderHistory().size());
        assertSame(order, customer.getOrderHistory().get(0));
    }

    @Test
    void addingSameProductTwiceMergesQuantities() {
        Customer customer = newCustomer();
        Product product = new Product("P001", "Carrot", Category.VEGETABLES, 2500, 50);

        Order order = new OrderBuilder()
                .forCustomer(customer)
                .addProduct(product, 2)
                .addProduct(product, 3)
                .withDeliveryDate(LocalDate.now().plusDays(1))
                .withTimeSlot(TimeSlot.MORNING)
                .build();

        assertEquals(1, order.getItems().size());
        assertEquals(5, order.getItems().get(0).getQuantity());
    }

    @Test
    void addProductRejectsNonPositiveQuantity() {
        Product product = new Product("P001", "Carrot", Category.VEGETABLES, 2500, 50);
        OrderBuilder builder = new OrderBuilder();
        assertThrows(IllegalArgumentException.class, () -> builder.addProduct(product, 0));
        assertThrows(IllegalArgumentException.class, () -> builder.addProduct(product, -1));
    }
}
