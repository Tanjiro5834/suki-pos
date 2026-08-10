package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.CustomerDAO;
import model.CartItem;
import model.Product;
import service.POSService;

import java.awt.*;

public class POSPanel extends JPanel {
    private final POSService posService = new POSService();
    private final CustomerDAO customerDAO = new CustomerDAO(); // needed for utang customer picker
    private final JTextField barcodeField = new JTextField();

    private final DefaultTableModel cartModel = new DefaultTableModel(
        new Object[]{"Product", "Qty", "Price", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };

    private final JTable cartTable = new JTable(cartModel);
    private final JLabel totalLabel = new JLabel("₱0.00", SwingConstants.RIGHT);

    public POSPanel() {
        System.out.println(">>> POSPanel constructor running");
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        cartTable.setRowHeight(28);

        add(buildScanBar(), BorderLayout.NORTH);
        add(new JScrollPane(cartTable), BorderLayout.CENTER);
        add(buildCheckoutBar(), BorderLayout.SOUTH);

        refreshCartTable(); // starts empty, but keeps state consistent from launch
    }

    private JPanel buildScanBar() {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        JLabel label = new JLabel("Scan / Enter Barcode:");
        barcodeField.setFont(barcodeField.getFont().deriveFont(16f));
        barcodeField.addActionListener(e -> handleBarcodeEntry());

        JButton searchBtn = new JButton("Search by Name");

        panel.add(label, BorderLayout.WEST);
        panel.add(barcodeField, BorderLayout.CENTER);
        panel.add(searchBtn, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildCheckoutBar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel totalPanel = new JPanel(new BorderLayout());
        JLabel totalTitle = new JLabel("TOTAL:");
        totalTitle.setFont(totalTitle.getFont().deriveFont(16f));
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 26f));
        totalPanel.add(totalTitle, BorderLayout.WEST);
        totalPanel.add(totalLabel, BorderLayout.EAST);

        JButton removeBtn = new JButton("Remove Selected");
        JButton cashBtn = new JButton("Checkout — CASH");
        cashBtn.setFont(cashBtn.getFont().deriveFont(Font.BOLD, 14f));
        JButton utangBtn = new JButton("Checkout — UTANG");
        utangBtn.setFont(utangBtn.getFont().deriveFont(Font.BOLD, 14f));

        JPanel buttonRow = new JPanel(new GridLayout(1, 3, 8, 0));
        buttonRow.add(removeBtn);
        buttonRow.add(cashBtn);
        buttonRow.add(utangBtn);

        panel.add(totalPanel, BorderLayout.NORTH);
        panel.add(buttonRow, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        for (CartItem item : posService.getCart()) {
            cartModel.addRow(new Object[]{
                    item.getProduct().getName(),
                    item.getQty(),
                    String.format("₱%.2f", item.getProduct().getSellPrice()),
                    String.format("₱%.2f", item.getSubtotal())
            });
        }
        totalLabel.setText(String.format("₱%.2f", posService.getCartTotal()));
    }

    private void handleBarcodeEntry() {
        String code = barcodeField.getText().trim();
        if (code.isEmpty()) return;

        Product product = posService.findByBarcode(code);
        if (product == null) {
            JOptionPane.showMessageDialog(this, "Product not found: " + code,
                    "Not Found", JOptionPane.WARNING_MESSAGE);
        } else {
            promptQtyAndAdd(product);
        }
        barcodeField.setText("");
        barcodeField.requestFocus();
    }

    private void promptQtyAndAdd(Product product) {
        String input = JOptionPane.showInputDialog(this,
                product.getName() + " (₱" + product.getSellPrice() + ", stock: " + product.getStockQty() + ")\nQty:",
                "1");
        if (input == null) return;
        try {
            int qty = Integer.parseInt(input.trim());
            posService.addToCart(product, qty);
            refreshCartTable();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid quantity", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Cannot Add", JOptionPane.WARNING_MESSAGE);
        }
    }
}