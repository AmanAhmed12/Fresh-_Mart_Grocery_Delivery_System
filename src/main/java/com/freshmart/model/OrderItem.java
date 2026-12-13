package com.freshmart.model;

/** One line of an order: a product and the quantity ordered. */
public class OrderItem {

    private final Product product;
    private final int quantity;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double lineTotal() {
        return product.getUnitPrice() * quantity;
    }
}
