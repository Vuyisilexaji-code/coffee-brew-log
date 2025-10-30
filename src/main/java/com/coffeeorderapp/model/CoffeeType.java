package com.coffeeorderapp.model;

import java.math.BigDecimal;

/**
 * CoffeeType is a simple list of coffee kinds with a base price.
 * I am keeping it very small and easy on purpose.
 */
public enum CoffeeType {
    ESPRESSO(new BigDecimal("50.50")),
    LATTE(new BigDecimal("45.50")),
    CAPPUCCINO(new BigDecimal("61.00"));

    private final BigDecimal basePrice;

    CoffeeType(BigDecimal basePrice) {
        if (basePrice == null) throw new IllegalArgumentException("basePrice is null");
        this.basePrice = basePrice;
    }

    /**
     * Gets the base price of this coffee before size and extras.
     */
    public BigDecimal getBasePrice() {
        return basePrice;
    }
}
