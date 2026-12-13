package com.freshmart;

import com.freshmart.customer.CustomerManager;
import com.freshmart.invoice.InvoiceGenerator;
import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Invoice;
import com.freshmart.model.Order;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;
import com.freshmart.order.builder.OrderBuilder;
import com.freshmart.pricing.decorator.BillComponent;
import com.freshmart.pricing.decorator.DeliveryFeeDecorator;
import com.freshmart.pricing.decorator.DiscountDecorator;
import com.freshmart.pricing.decorator.ProductTotalComponent;
import com.freshmart.pricing.decorator.TaxDecorator;
import com.freshmart.pricing.strategy.DairyPricingStrategy;
import com.freshmart.pricing.strategy.FruitPricingStrategy;
import com.freshmart.pricing.strategy.HouseholdEssentialsPricingStrategy;
import com.freshmart.pricing.strategy.PricingStrategy;
import com.freshmart.pricing.strategy.PricingStrategyFactory;
import com.freshmart.pricing.strategy.VegetablePricingStrategy;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PricingAndInvoiceTest {

    @Test
    void vegetableStrategyRatesMatchTable1() {
        PricingStrategy strategy = new VegetablePricingStrategy();
        assertEquals(300.0, strategy.getDeliveryFee());
        assertEquals(2000.0, strategy.getMinimumOrderValue());
        assertEquals(0.05, strategy.getDiscountRate());
        assertEquals(0.05, strategy.getTaxRate());
    }

    @Test
    void fruitStrategyRatesMatchTable1() {
        PricingStrategy strategy = new FruitPricingStrategy();
        assertEquals(350.0, strategy.getDeliveryFee());
        assertEquals(2500.0, strategy.getMinimumOrderValue());
        assertEquals(0.05, strategy.getDiscountRate());
        assertEquals(0.05, strategy.getTaxRate());
    }

    @Test
    void dairyStrategyRatesMatchTable1() {
        PricingStrategy strategy = new DairyPricingStrategy();
        assertEquals(400.0, strategy.getDeliveryFee());
        assertEquals(3000.0, strategy.getMinimumOrderValue());
        assertEquals(0.08, strategy.getDiscountRate());
        assertEquals(0.08, strategy.getTaxRate());
    }

    @Test
    void householdEssentialsStrategyRatesMatchTable1() {
        PricingStrategy strategy = new HouseholdEssentialsPricingStrategy();
        assertEquals(500.0, strategy.getDeliveryFee());
        assertEquals(4000.0, strategy.getMinimumOrderValue());
        assertEquals(0.10, strategy.getDiscountRate());
        assertEquals(0.10, strategy.getTaxRate());
    }

    @Test
    void factoryResolvesCorrectStrategyPerCategory() {
        assertInstanceOf(VegetablePricingStrategy.class, PricingStrategyFactory.forCategory(Category.VEGETABLES));
        assertInstanceOf(FruitPricingStrategy.class, PricingStrategyFactory.forCategory(Category.FRUITS));
        assertInstanceOf(DairyPricingStrategy.class, PricingStrategyFactory.forCategory(Category.DAIRY));
        assertInstanceOf(HouseholdEssentialsPricingStrategy.class, PricingStrategyFactory.forCategory(Category.HOUSEHOLD_ESSENTIALS));
    }

    @Test
    void decoratorChainComputesAmountsCorrectlyWhenDiscountEligible() {
        BillComponent base = new ProductTotalComponent(10000.0);
        DiscountDecorator discounted = new DiscountDecorator(base, 0.05, true);
        assertEquals(500.0, discounted.getDiscountAmount());
        assertEquals(9500.0, discounted.getAmount());

        DeliveryFeeDecorator withDelivery = new DeliveryFeeDecorator(discounted, 300.0);
        assertEquals(9800.0, withDelivery.getAmount());

        TaxDecorator withTax = new TaxDecorator(withDelivery, 0.05, discounted.getAmount());
        assertEquals(475.0, withTax.getTaxAmount());
        assertEquals(10275.0, withTax.getAmount());
    }

    @Test
    void decoratorChainAppliesNoDiscountWhenNotEligible() {
        BillComponent base = new ProductTotalComponent(1000.0);
        DiscountDecorator discounted = new DiscountDecorator(base, 0.05, false);
        assertEquals(0.0, discounted.getDiscountAmount());
        assertEquals(1000.0, discounted.getAmount());
        assertFalse(discounted.isEligible());
    }

    private Customer customerWith(CustomerManager customerManager) {
        return customerManager.register("NIC1", "Jane Doe", "0711234567", "123 Main St", "jane@example.com");
    }

    @Test
    void invoiceHasNoDiscountWhenOrderProductTotalAtOrBelowThreshold() {
        CustomerManager customerManager = new CustomerManager();
        Customer customer = customerWith(customerManager);
        Product vegetable = new Product("P001", "Carrot", Category.VEGETABLES, 2000, 50);

        Order order = new OrderBuilder()
                .forCustomer(customer)
                .addProduct(vegetable, 1)
                .withDeliveryDate(LocalDate.now().plusDays(1))
                .withTimeSlot(TimeSlot.MORNING)
                .build();

        Invoice invoice = new InvoiceGenerator().generate(order);
        assertEquals(0.0, invoice.getTotalDiscount());
        assertEquals(2000.0, invoice.getProductTotal());
        assertEquals(300.0, invoice.getTotalDeliveryFee());
        assertEquals(100.0, invoice.getTotalTax());
        assertEquals(2400.0, invoice.getFinalPayableAmount(), 0.001);
    }

    @Test
    void invoiceAppliesDiscountWhenOrderProductTotalExceedsThreshold() {
        CustomerManager customerManager = new CustomerManager();
        Customer customer = customerWith(customerManager);
        Product dairy = new Product("P001", "Cheese", Category.DAIRY, 11000, 50);

        Order order = new OrderBuilder()
                .forCustomer(customer)
                .addProduct(dairy, 1)
                .withDeliveryDate(LocalDate.now().plusDays(1))
                .withTimeSlot(TimeSlot.MORNING)
                .build();

        Invoice invoice = new InvoiceGenerator().generate(order);
        double expectedDiscount = 11000 * 0.08;
        double expectedTaxableBase = 11000 - expectedDiscount;
        double expectedTax = expectedTaxableBase * 0.08;

        assertEquals(expectedDiscount, invoice.getTotalDiscount(), 0.001);
        assertEquals(400.0, invoice.getTotalDeliveryFee());
        assertEquals(expectedTax, invoice.getTotalTax(), 0.001);
        assertEquals(expectedTaxableBase + 400.0 + expectedTax, invoice.getFinalPayableAmount(), 0.001);
        assertEquals(1, invoice.getCategoryBreakdowns().size());
        assertEquals(Category.DAIRY, invoice.getCategoryBreakdowns().get(0).getCategory());
    }

    @Test
    void invoiceGroupsMultipleCategoriesSeparatelyAndSumsTotals() {
        CustomerManager customerManager = new CustomerManager();
        Customer customer = customerWith(customerManager);
        Product vegetable = new Product("P001", "Carrot", Category.VEGETABLES, 2000, 50);
        Product fruit = new Product("P002", "Apple", Category.FRUITS, 2500, 50);

        Order order = new OrderBuilder()
                .forCustomer(customer)
                .addProduct(vegetable, 1)
                .addProduct(fruit, 1)
                .withDeliveryDate(LocalDate.now().plusDays(1))
                .withTimeSlot(TimeSlot.MORNING)
                .build();

        Invoice invoice = new InvoiceGenerator().generate(order);
        assertEquals(2, invoice.getCategoryBreakdowns().size());
        assertEquals(4500.0, invoice.getProductTotal());
        assertEquals(300.0 + 350.0, invoice.getTotalDeliveryFee());
    }
}
