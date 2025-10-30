package com.coffeeorderapp;

import com.coffeeorderapp.model.CoffeeType;
import com.coffeeorderapp.model.OrderItem;
import com.coffeeorderapp.model.Size;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Simple tests for OrderItem price calculation.
 * Numbers are small and easy to follow.
 */
public class OrderItemTest {

    @Test
    void unitPrice_includesSizeAndExtras() {
        // Espresso base 2.50 + Large 1.00 + milk 0.20 + sugar 0.10 = 3.80
        OrderItem item = new OrderItem(CoffeeType.ESPRESSO, Size.LARGE, 1, true, true);
        assertEquals(3.80, item.calculateUnitPrice(), 0.0001);
    }

    @Test
    void lineTotal_isUnitPriceTimesQuantity() {
        // Latte base 3.50 + Medium 0.50 + no milk + sugar 0.10 = 4.10 per cup
        // quantity 3 => 12.30
        OrderItem item = new OrderItem(CoffeeType.LATTE, Size.MEDIUM, 3, false, true);
        assertEquals(12.30, item.calculateLineTotal(), 0.0001);
    }
}
