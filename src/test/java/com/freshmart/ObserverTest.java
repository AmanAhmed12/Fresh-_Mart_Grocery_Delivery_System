package com.freshmart;

import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.model.OrderStatusType;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;
import com.freshmart.observer.OrderObserver;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ObserverTest {

    private Customer newCustomer() {
        return new Customer("C001", "NIC1", "Jane Doe", "0711234567", "123 Main St", "jane@example.com");
    }

    private Order newOrder(Customer customer) {
        Product product = new Product("P001", "Carrot (1kg)", Category.VEGETABLES, 2500, 50);
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(product, 1));
        return new Order("O001", customer, items, LocalDate.now().plusDays(1), TimeSlot.MORNING);
    }

    @Test
    void customerReceivesPlacedNotificationAutomaticallyOnOrderCreation() {
        Customer customer = newCustomer();
        Order order = newOrder(customer);

        assertEquals(1, customer.getNotifications().size());
        assertTrue(customer.getNotifications().get(0).contains("PLACED"));
        assertTrue(customer.getNotifications().get(0).contains(order.getOrderId()));
    }

    @Test
    void markOutForDeliveryNotifiesCustomerWithOldAndNewStatus() {
        Customer customer = newCustomer();
        Order order = newOrder(customer);

        order.markOutForDelivery();

        assertEquals(2, customer.getNotifications().size());
        String last = customer.getNotifications().get(1);
        assertTrue(last.contains("Placed"));
        assertTrue(last.contains("Out for Delivery"));
        assertEquals(OrderStatusType.OUT_FOR_DELIVERY, order.getStatus());
    }

    @Test
    void fullLifecycleProducesOneNotificationPerTransition() {
        Customer customer = newCustomer();
        Order order = newOrder(customer);

        order.markOutForDelivery();
        order.markDelivered();

        assertEquals(3, customer.getNotifications().size());
        assertEquals(OrderStatusType.DELIVERED, order.getStatus());
        assertTrue(customer.getNotifications().get(2).contains("Delivered"));
    }

    @Test
    void cancelFromPlacedNotifiesCustomer() {
        Customer customer = newCustomer();
        Order order = newOrder(customer);

        order.cancel();

        assertEquals(2, customer.getNotifications().size());
        assertEquals(OrderStatusType.CANCELLED, order.getStatus());
        assertTrue(customer.getNotifications().get(1).contains("Cancelled"));
    }

    @Test
    void additionalObserverReceivesSameNotificationsAsCustomer() {
        Customer customer = newCustomer();
        Order order = newOrder(customer);

        List<OrderStatusType> seenNewStatuses = new ArrayList<>();
        OrderObserver spy = (o, oldStatus, newStatus) -> seenNewStatuses.add(newStatus);
        order.registerObserver(spy);

        order.markOutForDelivery();
        order.markDelivered();

        assertEquals(List.of(OrderStatusType.OUT_FOR_DELIVERY, OrderStatusType.DELIVERED), seenNewStatuses);
    }

    @Test
    void removedObserverStopsReceivingNotifications() {
        Customer customer = newCustomer();
        Order order = newOrder(customer);

        List<OrderStatusType> seenNewStatuses = new ArrayList<>();
        OrderObserver spy = (o, oldStatus, newStatus) -> seenNewStatuses.add(newStatus);
        order.registerObserver(spy);
        order.removeObserver(spy);

        order.markOutForDelivery();

        assertTrue(seenNewStatuses.isEmpty());
        assertEquals(2, customer.getNotifications().size());
    }

    @Test
    void registeringSameObserverTwiceDoesNotDuplicateNotifications() {
        Customer customer = newCustomer();
        Order order = newOrder(customer);

        order.registerObserver(customer);
        order.markOutForDelivery();

        assertEquals(2, customer.getNotifications().size());
    }
}
