package com.coffeeorderapp.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Order holds many OrderItem objects and can add them up.
 * Keeping the code very simple and readable for beginners.
 */
public class Order {
    private final List<OrderItem> items = new ArrayList<>();

    /**
     * Adds one item to this order. Null is not allowed.
     */
    public void addItem(OrderItem item) {
        if (item == null) throw new IllegalArgumentException("item is null");
        items.add(item);
    }

    /**
     * Removes all items from the order, resetting it to an empty state.
     */
    public void clear() {
        items.clear();
    }

    /**
     * Returns an unmodifiable view so callers cannot change the list directly.
     */
    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    /**
     * Calculates the whole order total by summing all item line totals.
     * No rounding is applied here; callers may format/round at the UI or storage boundary.
     */
    public double calculateTotal() {
        double sum = 0.0;
        for (OrderItem it : items) {
            sum += it.calculateLineTotal();
        }
        return sum;
    }
}
