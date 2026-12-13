package com.freshmart.model;

/**
 * A single grocery product record. Stock status defaults from stock quantity
 * (see Assumption A2) but can be overridden manually by the administrator.
 */
public class Product {

    private final String productId;
    private String name;
    private Category category;
    private double unitPrice;
    private int stockQuantity;
    private StockStatus stockStatus;

    public Product(String productId, String name, Category category, double unitPrice, int stockQuantity) {
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        setStockQuantity(stockQuantity);
    }

    public static StockStatus deriveStatusFromQuantity(int quantity) {
        if (quantity <= 0) {
            return StockStatus.OUT_OF_STOCK;
        } else if (quantity <= 10) {
            return StockStatus.LOW_STOCK;
        } else {
            return StockStatus.IN_STOCK;
        }
    }

    public String getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    /** Updates quantity and re-derives the default stock status from it. */
    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
        this.stockStatus = deriveStatusFromQuantity(stockQuantity);
    }

    public StockStatus getStockStatus() {
        return stockStatus;
    }

    /** Allows the administrator to manually override the derived stock status. */
    public void setStockStatus(StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    @Override
    public String toString() {
        return productId + " - " + name + " (" + category + ")";
    }
}
