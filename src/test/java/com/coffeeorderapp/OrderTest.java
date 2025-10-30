package com.coffeeorderapp;

import com.coffeeorderapp.model.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for the whole order total.
 */
public class OrderTest {

    @Test
    void orderTotal_sumsAllItemsRoundedTo2Decimals() {
        Order order = new Order();
        // Item1: Latte medium with milk and sugar: 3.50 + 0.50 + 0.20 + 0.10 = 4.30, qty 1 => 4.30
        order.addItem(new OrderItem(CoffeeType.LATTE, Size.MEDIUM, 1, true, true));
        // Item2: Espresso large no extras: 2.50 + 1.00 = 3.50, qty 2 => 7.00
        order.addItem(new OrderItem(CoffeeType.ESPRESSO, Size.LARGE, 2, false, false));
        // Total should be 11.30
        assertEquals(11.30, order.calculateTotal(), 0.0001);
    }
}
