package com.coffeeorderapp.ui;

import com.coffeeorderapp.model.CoffeeType;
import com.coffeeorderapp.model.Order;
import com.coffeeorderapp.model.OrderItem;
import com.coffeeorderapp.model.Size;
import com.coffeeorderapp.storage.PurchaseStorage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.nio.file.Path;

/**
 * Very simple Swing GUI for the Coffee Order App (beginner style).
 * It lets the user pick a coffee, size, extras, and quantity, add items,
 * and see a running total in South African Rand (ZAR).
 */
public class CoffeeOrderFrame extends JFrame {
    private final JComboBox<CoffeeType> coffeeCombo;
    private final JComboBox<Size> sizeCombo;
    private final JCheckBox milkCheck;
    private final JCheckBox sugarCheck;
    private final JSpinner qtySpinner;
    private final JButton addButton;
    private final JButton clearButton;
    private final JButton checkoutButton;
    private final DefaultListModel<String> listModel;
    private final JList<String> itemsList;
    private final JLabel totalLabel;

    private final Order order = new Order();
    private final NumberFormat zar = NumberFormat.getCurrencyInstance(new Locale("en", "ZA"));

    public CoffeeOrderFrame() {
        super("Vee's Coffee Cafe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 450);
        setLocationRelativeTo(null);

        // Root panel with padding
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        setContentPane(root);

        // Header with decorative coffee image and the form below it
        JPanel header = new JPanel(new BorderLayout(0, 10));

        CoffeeImagePanel imagePanel = new CoffeeImagePanel();
        header.add(imagePanel, BorderLayout.NORTH);

        // Top form panel (inputs)
        JPanel form = new JPanel();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.anchor = GridBagConstraints.WEST;

        coffeeCombo = new JComboBox<>(CoffeeType.values());
        sizeCombo = new JComboBox<>(Size.values());
        milkCheck = new JCheckBox("Milk (+0.20)");
        sugarCheck = new JCheckBox("Sugar (+0.10)");
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        addButton = new JButton("Add Item");
        clearButton = new JButton("Clear Order");
        checkoutButton = new JButton("Checkout");

        int row = 0;
        // Coffee label + combo
        gc.gridx = 0; gc.gridy = row; form.add(new JLabel("Coffee:"), gc);
        gc.gridx = 1; gc.gridy = row; form.add(coffeeCombo, gc);
        row++;

        // Size label + combo
        gc.gridx = 0; gc.gridy = row; form.add(new JLabel("Size:"), gc);
        gc.gridx = 1; gc.gridy = row; form.add(sizeCombo, gc);
        row++;

        // Extras
        gc.gridx = 0; gc.gridy = row; form.add(new JLabel("Extras:"), gc);
        JPanel extrasPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        extrasPanel.add(milkCheck);
        extrasPanel.add(sugarCheck);
        gc.gridx = 1; gc.gridy = row; form.add(extrasPanel, gc);
        row++;

        // Quantity
        gc.gridx = 0; gc.gridy = row; form.add(new JLabel("Quantity:"), gc);
        gc.gridx = 1; gc.gridy = row; form.add(qtySpinner, gc);
        row++;

        // Buttons row
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        buttonsPanel.add(addButton);
        buttonsPanel.add(clearButton);
        buttonsPanel.add(checkoutButton);
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 2; form.add(buttonsPanel, gc);
        gc.gridwidth = 1;

        header.add(form, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Center: items list
        listModel = new DefaultListModel<>();
        itemsList = new JList<>(listModel);
        JScrollPane scroll = new JScrollPane(itemsList);
        root.add(scroll, BorderLayout.CENTER);

        // South: total label
        totalLabel = new JLabel("Total: " + zar.format(0));
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));
        root.add(totalLabel, BorderLayout.SOUTH);

        // Wire actions
        addButton.addActionListener(e -> onAddItem());
        clearButton.addActionListener(e -> onClear());
        checkoutButton.addActionListener(e -> onCheckout());
    }

    private void onAddItem() {
        CoffeeType type = (CoffeeType) coffeeCombo.getSelectedItem();
        Size size = (Size) sizeCombo.getSelectedItem();
        boolean milk = milkCheck.isSelected();
        boolean sugar = sugarCheck.isSelected();
        int qty = (Integer) qtySpinner.getValue();

        try {
            OrderItem item = new OrderItem(type, size, qty, milk, sugar);
            order.addItem(item);

            String unit = zar.format(item.calculateUnitPrice());
            String line = zar.format(item.calculateLineTotal());
            String label = qty + " x " + size + " " + type
                    + (milk ? " with milk" : "")
                    + (sugar ? " with sugar" : "")
                    + " (unit: " + unit + ") => " + line;
            listModel.addElement(label);
            refreshTotal();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not add item: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onClear() {
        // Clear the underlying order model and reset the UI state (improved behavior)
        order.clear();
        listModel.clear();
        // Reset inputs to defaults
        coffeeCombo.setSelectedIndex(0);
        sizeCombo.setSelectedIndex(0);
        milkCheck.setSelected(false);
        sugarCheck.setSelected(false);
        qtySpinner.setValue(1);
        // Update total label
        refreshTotal();
    }

    private void onCheckout() {
        double total = order.calculateTotal();
        String message;
        try {
            PurchaseStorage storage = new PurchaseStorage();
            Path savedTo = storage.saveOrder(order);
            message = "Your total is: " + zar.format(total) +
                    "\nOrder saved to: " + savedTo.toAbsolutePath() +
                    "\nThank you!";
        } catch (Exception ioEx) {
            message = "Your total is: " + zar.format(total) +
                    "\n(Note: Could not save order: " + ioEx.getMessage() + ")" +
                    "\nThank you!";
        }
        JOptionPane.showMessageDialog(this,
                message,
                "Checkout",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshTotal() {
        double total = order.calculateTotal();
        totalLabel.setText("Total: " + zar.format(total));
    }
}
