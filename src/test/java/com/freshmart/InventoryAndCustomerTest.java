package com.freshmart;

import com.freshmart.customer.CustomerManager;
import com.freshmart.inventory.InventoryManager;
import com.freshmart.model.Category;
import com.freshmart.model.Customer;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InventoryAndCustomerTest {

    private InventoryManager inventoryManager;
    private CustomerManager customerManager;

    @BeforeEach
    void setUp() {
        inventoryManager = new InventoryManager();
        customerManager = new CustomerManager();
    }

    @Test
    void addProductRejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryManager.addProduct("  ", Category.VEGETABLES, 100, 10));
    }

    @Test
    void addProductRejectsNonPositivePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryManager.addProduct("Carrot", Category.VEGETABLES, 0, 10));
    }

    @Test
    void addProductRejectsNegativeStock() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryManager.addProduct("Carrot", Category.VEGETABLES, 100, -1));
    }

    @Test
    void stockStatusIsDerivedFromQuantityAtBoundaries() {
        assertEquals(StockStatus.OUT_OF_STOCK, Product.deriveStatusFromQuantity(0));
        assertEquals(StockStatus.LOW_STOCK, Product.deriveStatusFromQuantity(1));
        assertEquals(StockStatus.LOW_STOCK, Product.deriveStatusFromQuantity(10));
        assertEquals(StockStatus.IN_STOCK, Product.deriveStatusFromQuantity(11));
    }

    @Test
    void addedProductGetsSequentialIdAndDerivedStatus() {
        Product product = inventoryManager.addProduct("Carrot (1kg)", Category.VEGETABLES, 120, 50);
        assertNotNull(product.getProductId());
        assertEquals(StockStatus.IN_STOCK, product.getStockStatus());
        assertEquals(1, inventoryManager.getAll().size());
    }

    @Test
    void updateProductChangesNameCategoryAndPriceButNotStock() {
        Product product = inventoryManager.addProduct("Carrot", Category.VEGETABLES, 120, 50);
        inventoryManager.updateProduct(product.getProductId(), "Big Carrot", Category.FRUITS, 150);
        assertEquals("Big Carrot", product.getName());
        assertEquals(Category.FRUITS, product.getCategory());
        assertEquals(150, product.getUnitPrice());
        assertEquals(50, product.getStockQuantity());
    }

    @Test
    void updateProductUnknownIdThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> inventoryManager.updateProduct("P999", "X", Category.VEGETABLES, 100));
    }

    @Test
    void updateStockQuantityReDerivesStatus() {
        Product product = inventoryManager.addProduct("Cabbage", Category.VEGETABLES, 150, 50);
        inventoryManager.updateStockQuantity(product.getProductId(), 0);
        assertEquals(StockStatus.OUT_OF_STOCK, product.getStockStatus());
        assertEquals(0, product.getStockQuantity());
    }

    @Test
    void updateStockQuantityRejectsNegative() {
        Product product = inventoryManager.addProduct("Cabbage", Category.VEGETABLES, 150, 50);
        assertThrows(IllegalArgumentException.class,
                () -> inventoryManager.updateStockQuantity(product.getProductId(), -5));
    }

    @Test
    void overrideStockStatusSetsStatusRegardlessOfQuantity() {
        Product product = inventoryManager.addProduct("Papaya", Category.FRUITS, 220, 50);
        inventoryManager.overrideStockStatus(product.getProductId(), StockStatus.OUT_OF_STOCK);
        assertEquals(StockStatus.OUT_OF_STOCK, product.getStockStatus());
        assertEquals(50, product.getStockQuantity());
    }

    @Test
    void removeProductDeletesItAndUnknownIdThrows() {
        Product product = inventoryManager.addProduct("Butter", Category.DAIRY, 680, 10);
        inventoryManager.removeProduct(product.getProductId());
        assertTrue(inventoryManager.getAll().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> inventoryManager.removeProduct(product.getProductId()));
    }

    @Test
    void getByCategoryFiltersCorrectly() {
        inventoryManager.addProduct("Carrot", Category.VEGETABLES, 120, 50);
        inventoryManager.addProduct("Banana", Category.FRUITS, 180, 40);
        inventoryManager.addProduct("Cabbage", Category.VEGETABLES, 150, 8);

        List<Product> vegetables = inventoryManager.getByCategory(Category.VEGETABLES);
        assertEquals(2, vegetables.size());
        assertTrue(vegetables.stream().allMatch(p -> p.getCategory() == Category.VEGETABLES));
    }

    @Test
    void searchByNameOrIdMatchesCaseInsensitiveSubstring() {
        Product carrot = inventoryManager.addProduct("Carrot (1kg)", Category.VEGETABLES, 120, 50);
        inventoryManager.addProduct("Banana (1kg)", Category.FRUITS, 180, 40);

        List<Product> byName = inventoryManager.searchByNameOrId("carrot");
        assertEquals(1, byName.size());
        assertEquals(carrot.getProductId(), byName.get(0).getProductId());

        List<Product> byId = inventoryManager.searchByNameOrId(carrot.getProductId().toLowerCase());
        assertEquals(1, byId.size());
    }

    @Test
    void findByIdReturnsEmptyForUnknownProduct() {
        assertTrue(inventoryManager.findById("NOPE").isEmpty());
    }

    @Test
    void registerRejectsBlankOrInvalidFields() {
        assertThrows(IllegalArgumentException.class,
                () -> customerManager.register("", "Name", "071", "Addr", "a@b.com"));
        assertThrows(IllegalArgumentException.class,
                () -> customerManager.register("NIC1", "", "071", "Addr", "a@b.com"));
        assertThrows(IllegalArgumentException.class,
                () -> customerManager.register("NIC1", "Name", "", "Addr", "a@b.com"));
        assertThrows(IllegalArgumentException.class,
                () -> customerManager.register("NIC1", "Name", "071", "", "a@b.com"));
        assertThrows(IllegalArgumentException.class,
                () -> customerManager.register("NIC1", "Name", "071", "Addr", "not-an-email"));
    }

    @Test
    void registerSucceedsAndAssignsSequentialCustomerId() {
        Customer customer = customerManager.register("NIC1", "Jane Doe", "0711234567", "123 Main St", "jane@example.com");
        assertNotNull(customer.getCustomerId());
        assertEquals("NIC1", customer.getNic());
        assertEquals(1, customerManager.getAll().size());
    }

    @Test
    void registerRejectsDuplicateNic() {
        customerManager.register("NIC1", "Jane Doe", "0711234567", "123 Main St", "jane@example.com");
        assertThrows(IllegalArgumentException.class,
                () -> customerManager.register("NIC1", "John Doe", "0719999999", "456 Side St", "john@example.com"));
    }

    @Test
    void loginReturnsCustomerOnlyForRegisteredNic() {
        customerManager.register("NIC1", "Jane Doe", "0711234567", "123 Main St", "jane@example.com");

        Optional<Customer> found = customerManager.login("NIC1");
        assertTrue(found.isPresent());
        assertEquals("Jane Doe", found.get().getFullName());

        assertTrue(customerManager.login("UNKNOWN").isEmpty());
        assertTrue(customerManager.login(null).isEmpty());
    }

    @Test
    void updateAccountValidatesAndUpdatesFields() {
        Customer customer = customerManager.register("NIC1", "Jane Doe", "0711234567", "123 Main St", "jane@example.com");

        customerManager.updateAccount(customer, "Jane Smith", "0722222222", "456 New St", "jane.smith@example.com");
        assertEquals("Jane Smith", customer.getFullName());
        assertEquals("0722222222", customer.getContactNumber());
        assertEquals("456 New St", customer.getDeliveryAddress());
        assertEquals("jane.smith@example.com", customer.getEmail());

        assertThrows(IllegalArgumentException.class,
                () -> customerManager.updateAccount(customer, "", "0722222222", "456 New St", "jane.smith@example.com"));
        assertThrows(IllegalArgumentException.class,
                () -> customerManager.updateAccount(customer, "Jane Smith", "0722222222", "456 New St", "invalid-email"));
    }
}
