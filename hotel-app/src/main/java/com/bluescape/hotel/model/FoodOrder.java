package com.bluescape.hotel.model;

import java.io.Serializable;

/** One food line on a room account. Price is computed with long arithmetic, so it cannot overflow. */
public final class FoodOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int MAX_QUANTITY = 50;

    private final MenuItem item;
    private final int quantity;
    private final long price;

    public FoodOrder(MenuItem item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Menu item is required");
        }
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY);
        }
        this.item = item;
        this.quantity = quantity;
        this.price = (long) quantity * item.getUnitPrice();
    }

    public MenuItem getItem() { return item; }
    public int getQuantity() { return quantity; }
    public long getPrice() { return price; }
}
