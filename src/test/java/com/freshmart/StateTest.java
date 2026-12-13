package com.freshmart;

import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.model.OrderStatusType;
import com.freshmart.model.Product;
import com.freshmart.model.TimeSlot;
import com.freshmart.order.state.CancelledState;
import com.freshmart.order.state.DeliveredState;
import com.freshmart.order.state.OrderState;
import com.freshmart.order.state.OutForDeliveryState;
import com.freshmart.order.state.PlacedState;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StateTest {

    private Order newOrder() {
        Customer customer = new Customer("C001", "NIC1", "Jane Doe", "0711234567", "123 Main St", "jane@example.com");
        Product product = new Product("P001", "Carrot", Category.VEGETABLES, 2500, 50);
        return new Order("O001", customer, List.of(new OrderItem(product, 1)), LocalDate.now().plusDays(1), TimeSlot.MORNING);
    }

    @Test
    void placedStateReportsPlacedStatus() {
        assertEquals(OrderStatusType.PLACED, new PlacedState().getStatus());
    }

    @Test
    void placedStateAllowsOutForDeliveryAndCancelButNotDelivered() {
        Order order = newOrder();
        assertDoesNotThrow(() -> new PlacedState().markOutForDelivery(order));
        assertThrows(IllegalStateException.class, () -> new PlacedState().markDelivered(order));
        assertDoesNotThrow(() -> new PlacedState().cancel(order));
    }

    @Test
    void outForDeliveryStateAllowsDeliveredButNotOutForDeliveryAgainOrCancel() {
        Order order = newOrder();
        OrderState state = new OutForDeliveryState();
        assertThrows(IllegalStateException.class, () -> state.markOutForDelivery(order));
        assertThrows(IllegalStateException.class, () -> state.cancel(order));
        assertDoesNotThrow(() -> state.markDelivered(order));
        assertEquals(OrderStatusType.DELIVERED, order.getStatus());
    }

    @Test
    void deliveredStateIsTerminalAndRejectsAllTransitions() {
        Order order = newOrder();
        OrderState state = new DeliveredState();
        assertThrows(IllegalStateException.class, () -> state.markOutForDelivery(order));
        assertThrows(IllegalStateException.class, () -> state.markDelivered(order));
        assertThrows(IllegalStateException.class, () -> state.cancel(order));
        assertEquals(OrderStatusType.DELIVERED, state.getStatus());
    }

    @Test
    void cancelledStateIsTerminalAndRejectsAllTransitions() {
        Order order = newOrder();
        OrderState state = new CancelledState();
        assertThrows(IllegalStateException.class, () -> state.markOutForDelivery(order));
        assertThrows(IllegalStateException.class, () -> state.markDelivered(order));
        assertThrows(IllegalStateException.class, () -> state.cancel(order));
        assertEquals(OrderStatusType.CANCELLED, state.getStatus());
    }

    @Test
    void orderLifecyclePlacedToOutForDeliveryToDelivered() {
        Order order = newOrder();
        assertTrue(order.isCancellable());

        order.markOutForDelivery();
        assertEquals(OrderStatusType.OUT_FOR_DELIVERY, order.getStatus());
        assertFalse(order.isCancellable());

        order.markDelivered();
        assertEquals(OrderStatusType.DELIVERED, order.getStatus());
        assertFalse(order.isCancellable());
    }

    @Test
    void cancellingAnOutForDeliveryOrderThroughOrderThrows() {
        Order order = newOrder();
        order.markOutForDelivery();
        IllegalStateException ex = assertThrows(IllegalStateException.class, order::cancel);
        assertTrue(ex.getMessage().contains("Out for Delivery"));
    }

    @Test
    void cancellingADeliveredOrderThroughOrderThrows() {
        Order order = newOrder();
        order.markOutForDelivery();
        order.markDelivered();
        IllegalStateException ex = assertThrows(IllegalStateException.class, order::cancel);
        assertTrue(ex.getMessage().contains("Delivered"));
    }

    @Test
    void cancellingAPlacedOrderThroughOrderSucceeds() {
        Order order = newOrder();
        order.cancel();
        assertEquals(OrderStatusType.CANCELLED, order.getStatus());
        assertFalse(order.isCancellable());
    }

    @Test
    void markingDeliveredBeforeOutForDeliveryThrows() {
        Order order = newOrder();
        IllegalStateException ex = assertThrows(IllegalStateException.class, order::markDelivered);
        assertTrue(ex.getMessage().contains("Out for Delivery"));
    }
}
