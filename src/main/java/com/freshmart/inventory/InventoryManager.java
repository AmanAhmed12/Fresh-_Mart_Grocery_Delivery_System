package com.freshmart.inventory;

import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.util.IdGenerator;
import com.freshmart.util.Validators;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Administrator-facing product and stock management: add/update/remove
 * products, update stock quantities/status, and view inventory by category.
 */
public class InventoryManager {

    private final Map<String, Product> products = new LinkedHashMap<>();

    public Product addProduct(String name, Category category, double unitPrice, int stockQuantity) {
        if (Validators.isBlank(name)) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be positive.");
        }
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        String id = IdGenerator.nextProductId();
        Product product = new Product(id, name, category, unitPrice, stockQuantity);
        products.put(id, product);
        return product;
    }

    public void updateProduct(String productId, String name, Category category, double unitPrice) {
        Product product = requireProduct(productId);
        if (Validators.isBlank(name)) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (unitPrice <= 0) {
            throw new IllegalArgumentException("Unit price must be positive.");
        }
        product.setName(name);
        product.setCategory(category);
        product.setUnitPrice(unitPrice);
    }

    public void removeProduct(String productId) {
        requireProduct(productId);
        products.remove(productId);
    }

    public void updateStockQuantity(String productId, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        requireProduct(productId).setStockQuantity(quantity);
    }

    public void overrideStockStatus(String productId, StockStatus status) {
        requireProduct(productId).setStockStatus(status);
    }

    public Optional<Product> findById(String productId) {
        return Optional.ofNullable(products.get(productId));
    }

    public List<Product> getAll() {
        return new ArrayList<>(products.values());
    }

    public List<Product> getByCategory(Category category) {
        List<Product> result = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.getCategory() == category) {
                result.add(product);
            }
        }
        return result;
    }

    public List<Product> searchByNameOrId(String query) {
        String normalized = query == null ? "" : query.trim().toLowerCase();
        List<Product> result = new ArrayList<>();
        for (Product product : products.values()) {
            if (product.getProductId().toLowerCase().contains(normalized)
                    || product.getName().toLowerCase().contains(normalized)) {
                result.add(product);
            }
        }
        return result;
    }

    private Product requireProduct(String productId) {
        Product product = products.get(productId);
        if (product == null) {
            throw new IllegalArgumentException("No product found with ID: " + productId);
        }
        return product;
    }
}
