package com.coffeeorderapp;

import com.coffeeorderapp.model.CoffeeType;
import com.coffeeorderapp.model.Order;
import com.coffeeorderapp.model.OrderItem;
import com.coffeeorderapp.model.Size;
import com.coffeeorderapp.storage.PurchaseStorage;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Scanner;
import java.nio.file.Path;

// Very simple main class (beginner style)
public class Main {
    // This is the real Java entry point.
    public static void main(String[] args) {
        // GUI is default; pass --console to use text mode
        if (args != null && args.length > 0 && "--console".equalsIgnoreCase(args[0])) {
            runConsole();
        } else {
            javax.swing.SwingUtilities.invokeLater(() -> {
                new com.coffeeorderapp.ui.CoffeeOrderFrame().setVisible(true);
            });
        }
    }

    // Runs the original interactive console flow (beginner style)
    private static void runConsole() {
        // Currency formatter for South African Rand
        NumberFormat zar = NumberFormat.getCurrencyInstance(new Locale("en", "ZA"));

        System.out.println("Welcome to Vee's Coffee Cafe!");
        System.out.println("I will be your waiter today. Let's build your order.\n");

        Order order = new Order();
        Scanner scanner = new Scanner(System.in);

        boolean addMore = true;
        while (addMore) {
            // 1) Ask for coffee type
            CoffeeType type = askCoffeeType(scanner);

            // 2) Ask for size
            Size size = askSize(scanner);

            // 3) Ask for milk
            boolean milk = askYesNo(scanner, "Would you like milk? (y/n): ");

            // 4) Ask for sugar
            boolean sugar = askYesNo(scanner, "Would you like sugar? (y/n): ");

            // 5) Ask for quantity
            int qty = askQuantity(scanner);

            // Add to order
            order.addItem(new OrderItem(type, size, qty, milk, sugar));
            System.out.println("Added: " + qty + " x " + size + " " + type + (milk ? " with milk" : "") + (sugar ? " with sugar" : "") + ".\n");

            // Ask if user wants to add another item
            addMore = askYesNo(scanner, "Would you like to add another item? (y/n): ");
            System.out.println();
        }

        // Print a simple receipt
        if (order.getItems().isEmpty()) {
            System.out.println("No items were ordered. Goodbye!");
            return;
        }

        System.out.println("Your order summary:");
        for (OrderItem item : order.getItems()) {
            String unitPriceStr = zar.format(item.calculateUnitPrice());
            String lineTotalStr = zar.format(item.calculateLineTotal());
            System.out.println("- " + item.getQuantity() + " x " + item.getSize() + " " + item.getType()
                    + " (unit: " + unitPriceStr + ") => " + lineTotalStr);
        }
        double total = order.calculateTotal();
        System.out.println("Total to pay: " + zar.format(total));

        // Save the order to a simple CSV file so we remember what was bought
        try {
            PurchaseStorage storage = new PurchaseStorage();
            Path savedTo = storage.saveOrder(order);
            System.out.println("Order saved to: " + savedTo.toAbsolutePath());
        } catch (Exception e) {
            System.out.println("(Note: Could not save order: " + e.getMessage() + ")");
        }

        System.out.println("\nThank you! Enjoy your coffee.");
    }

    // Helper methods below are simple and heavily commented to be beginner-friendly

    private static CoffeeType askCoffeeType(Scanner scanner) {
        while (true) {
            System.out.println("Please choose your coffee type:");
            int i = 1;
            for (CoffeeType ct : CoffeeType.values()) {
                System.out.println("  " + i + ") " + ct + " (base: " + ct.getBasePrice() + ")");
                i++;
            }
            System.out.print("Enter number (1-" + CoffeeType.values().length + "): ");
            String input = readLine(scanner);
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= CoffeeType.values().length) {
                    return CoffeeType.values()[choice - 1];
                }
            } catch (NumberFormatException ignored) {
                // fall-through to reprompt
            }
            System.out.println("Sorry, that was not a valid choice. Let's try again.\n");
        }
    }

    private static Size askSize(Scanner scanner) {
        while (true) {
            System.out.println("Please choose a size:");
            System.out.println("  1) SMALL (+0.00)");
            System.out.println("  2) MEDIUM (+0.50)");
            System.out.println("  3) LARGE (+1.00)");
            System.out.print("Enter number (1-3): ");
            String input = readLine(scanner);
            if ("1".equals(input)) return Size.SMALL;
            if ("2".equals(input)) return Size.MEDIUM;
            if ("3".equals(input)) return Size.LARGE;
            System.out.println("Sorry, that was not a valid choice. Let's try again.\n");
        }
    }

    private static boolean askYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = readLine(scanner).toLowerCase();
            if (input.equals("y") || input.equals("yes")) return true;
            if (input.equals("n") || input.equals("no")) return false;
            System.out.println("Please answer with 'y' or 'n'.");
        }
    }

    private static int askQuantity(Scanner scanner) {
        while (true) {
            System.out.print("How many cups would you like? (positive number): ");
            String input = readLine(scanner);
            try {
                int q = Integer.parseInt(input);
                if (q > 0) return q;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Quantity must be a whole number greater than 0.\n");
        }
    }

    private static String readLine(Scanner scanner) {
        try {
            String s = scanner.nextLine();
            if (s == null) return ""; // just in case
            return s.trim();
        } catch (Exception e) {
            // If input stream closes (like Ctrl+D), return empty to trigger validation and possibly exit gracefully
            return "";
        }
    }
}
