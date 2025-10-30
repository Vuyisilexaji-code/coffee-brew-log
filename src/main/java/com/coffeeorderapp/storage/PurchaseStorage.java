package com.coffeeorderapp.storage;

import com.coffeeorderapp.model.Order;
import com.coffeeorderapp.model.OrderItem;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Very small helper that saves what was bought to a simple CSV file.
 * This keeps things beginner-friendly: one line per order, appended to data/orders.csv
 */
public class PurchaseStorage {
    // Where we store the file. It will be relative to where the app runs from.
    private final Path dataDir;
    private final Path ordersFile;

    // Currency formatter for South African Rand (ZAR)
    private final NumberFormat zar = NumberFormat.getCurrencyInstance(new Locale("en", "ZA"));

    public PurchaseStorage() {
        String userDir = System.getProperty("user.dir");
        this.dataDir = Paths.get(userDir, "data");
        this.ordersFile = dataDir.resolve("orders.csv");
    }

    /**
     * Saves the whole order as one line in the CSV file and returns the file path.
     * The CSV columns are:
     * timestampISO,total,totalZar,itemCount,itemsSummary
     */
    public Path saveOrder(Order order) throws IOException {
        if (order == null) throw new IllegalArgumentException("order is null");

        // Make sure the data folder exists
        if (!Files.exists(dataDir)) {
            Files.createDirectories(dataDir);
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        double total = order.calculateTotal();
        String totalPlain = Double.toString(total);
        String totalStr = zar.format(total);
        int itemCount = order.getItems().size();
        String itemsSummary = buildItemsSummary(order);

        String csvLine = escape(timestamp) + "," + totalPlain + "," + escape(totalStr) + "," + itemCount + "," + escape(itemsSummary) + System.lineSeparator();

        try (BufferedWriter w = Files.newBufferedWriter(ordersFile, StandardCharsets.UTF_8,
                Files.exists(ordersFile) ? java.nio.file.StandardOpenOption.APPEND : java.nio.file.StandardOpenOption.CREATE)) {
            w.write(csvLine);
        }
        return ordersFile;
    }

    // Build a compact human-readable summary for items, like:
    // "2x LARGE LATTE [milk][sugar]; 1x SMALL ESPRESSO"
    private String buildItemsSummary(Order order) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (OrderItem it : order.getItems()) {
            if (!first) sb.append("; ");
            first = false;
            sb.append(it.getQuantity()).append("x ")
              .append(it.getSize()).append(" ")
              .append(it.getType());
            if (it.hasMilk()) sb.append(" [milk]");
            if (it.hasSugar()) sb.append(" [sugar]");
        }
        return sb.toString();
    }

    // Very tiny CSV escaping: wrap in quotes and replace inner quotes with doubled quotes
    private String escape(String s) {
        if (s == null) return "";
        String q = s.replace("\"", "\"\"");
        return '"' + q + '"';
    }
}
