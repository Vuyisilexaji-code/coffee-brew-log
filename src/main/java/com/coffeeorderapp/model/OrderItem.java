package com.coffeeorderapp.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * OrderItem represents one line in an order: a coffee type, a size,
 * a quantity, and whether it has milk and sugar.
 * I added simple methods to calculate prices.
 */
public class OrderItem {
    private static final BigDecimal MILK_ADDON = new BigDecimal("0.20");
    private static final BigDecimal SUGAR_ADDON = new BigDecimal("0.10");
    private static final BigDecimal HONEY_ADDON = new BigDecimal("3.00");

    private final CoffeeType type;
    private final Size size;
    private final int quantity;
    private final boolean milk; // extra +0.20
    private final boolean sugar; // extra +0.10
    private final boolean honey; // extra +3.00

    public OrderItem(CoffeeType type, Size size, int quantity, boolean milk, boolean sugar, boolean honey) {
        this.honey = honey;
        // basic checks because I am a beginner and want to avoid obvious mistakes
        if (type == null) throw new IllegalArgumentException("type is null");
        if (size == null) throw new IllegalArgumentException("size is null");
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be > 0");
        this.type = type;
        this.size = size;
        this.quantity = quantity;
        this.milk = milk;
        this.sugar = sugar;
    }

    // Backwards-compatible constructor (no honey option)
    public OrderItem(CoffeeType type, Size size, int quantity, boolean milk, boolean sugar) {
        this(type, size, quantity, milk, sugar, false);
    }

    public CoffeeType getType() {
        return type;
    }

    public Size getSize() {
        return size;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean hasMilk() {
        return milk;
    }

    public boolean hasSugar() {
        return sugar;
    }

    /**
     * Calculates the price for one cup for this item.
     * Returns a double to keep things simple for beginners/tests.
     */
    public double calculateUnitPrice() {
        BigDecimal price = type.getBasePrice().add(size.getPriceAddOn());
        if (milk) price = price.add(MILK_ADDON);
        if (sugar) price = price.add(SUGAR_ADDON);
        return price.doubleValue();
    }

    /**
     * Calculates the price for the whole line (unit price * quantity).
     * Returns a double.
     */
    public double calculateLineTotal() {
        return calculateUnitPrice() * quantity;
    }
}
