package com.coffeeorderapp.model;

import java.math.BigDecimal;

/**
 * Size represents cup sizes and how much extra they add to the base price.
 * I used very simple numbers to keep it easy.
 */
public enum Size {
    SMALL(new BigDecimal("0.00")),
    MEDIUM(new BigDecimal("0.50")),
    LARGE(new BigDecimal("1.00"));

    private final BigDecimal priceAddOn;

    Size(BigDecimal priceAddOn) {
        if (priceAddOn == null) throw new IllegalArgumentException("priceAddOn is null");
        this.priceAddOn = priceAddOn;
    }

    /**
     * How much this size adds to the base coffee price.
     */
    public BigDecimal getPriceAddOn() {
        return priceAddOn;
    }
}
