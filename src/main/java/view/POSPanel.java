package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.CustomerDAO;
import model.CartItem;
import model.Customer;
import model.Product;
import model.Staff;
import model.Sale;
import service.POSService;
import service.ReceiptService;

import java.awt.*;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class POSPanel extends JPanel {
    private final POSService posService = new POSService();
    private final ReceiptService receiptService = new ReceiptService();
    private final CustomerDAO customerDAO = new CustomerDAO(); // needed for utang customer picker
    private final JTextField barcodeField = new JTextField();
    private final Staff cashier;

    private final DefaultTableModel cartModel = new DefaultTableModel(
        new Object[]{"Product", "Qty", "Price", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };

    private final JTable cartTable = new JTable(cartModel);
    private final JLabel totalLabel = new JLabel("₱0.00", SwingConstants.RIGHT);

    public POSPanel(Staff cashier) {
        this.cashier = cashier;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        cartTable.setRowHeight(28);

        add(buildScanBar(), BorderLayout.NORTH);
        add(new JScrollPane(cartTable), BorderLayout.CENTER);
        add(buildCheckoutBar(), BorderLayout.SOUTH);

        refreshCartTable();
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
        removeBtn.addActionListener(e -> handleRemoveSelected());

        JButton cashBtn = new JButton("Checkout — CASH");
        cashBtn.setFont(cashBtn.getFont().deriveFont(Font.BOLD, 14f));
        cashBtn.addActionListener(e -> handleCheckout("CASH"));

        JButton utangBtn = new JButton("Checkout — UTANG");
        utangBtn.setFont(utangBtn.getFont().deriveFont(Font.BOLD, 14f));
        utangBtn.addActionListener(e -> handleCheckout("UTANG"));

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

        try {
            Product product = posService.findByBarcode(code);
            if (product == null) {
                JOptionPane.showMessageDialog(this, "Product not found: " + code,
                        "Not Found", JOptionPane.WARNING_MESSAGE);
            } else {
                promptQtyAndAdd(product);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            barcodeField.setText("");
            barcodeField.requestFocus();
        }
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

    private void handleRemoveSelected() {
        int row = cartTable.getSelectedRow();
        if (row == -1) return;
        posService.removeFromCart(row);
        refreshCartTable();
    }

    private Long promptForCustomer() {
        try {
            List<Customer> customers = customerDAO.findAllWithBalance();
            if (customers.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No customers found — add one in the Utang tab first.",
                        "No Customers", JOptionPane.WARNING_MESSAGE);
                return null;
            }
            Customer selected = (Customer) JOptionPane.showInputDialog(this,
                    "Select customer:", "Utang Sale",
                    JOptionPane.PLAIN_MESSAGE, null,
                    customers.toArray(), customers.get(0));
            return selected != null ? selected.getId() : null;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void handleCheckout(String paymentType) {
        if (posService.getCart().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty", "Cannot Checkout", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long customerId = null;
        if ("UTANG".equals(paymentType)) {
            customerId = promptForCustomer();
            if (customerId == null) return;
        }

        List<CartItem> soldItems = new ArrayList<>(posService.getCart());

        try {
            Sale sale = posService.checkout(paymentType, customerId);
            String receiptText = receiptService.buildReceiptText(sale, soldItems, cashier);

            int choice = JOptionPane.showOptionDialog(this,
                    "Sale #" + sale.getId() + " complete — ₱" + String.format("%.2f", sale.getTotalAmount()),
                    "Success", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                    null, new Object[]{"Print", "Save to file", "Skip"}, "Skip");

            if (choice == 0) {
                receiptService.print(receiptText);
            } else if (choice == 1) {
                Path saved = receiptService.saveToFile(receiptText, sale);
                JOptionPane.showMessageDialog(this, "Saved to " + saved.toAbsolutePath());
            }

            refreshCartTable();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Checkout failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Invalid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Receipt failed: " + e.getMessage(),
                    "Receipt Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}