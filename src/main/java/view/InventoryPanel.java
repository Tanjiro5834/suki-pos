package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.ProductDAO;
import model.Product;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class InventoryPanel extends JPanel {

    private final ProductDAO productDAO = new ProductDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Barcode", "Name", "Unit", "Cost", "Price", "Stock", "Low Stock?"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);

    public InventoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton addBtn = new JButton("Add Product");
        addBtn.addActionListener(e -> handleAddProduct());

        JButton editBtn = new JButton("Edit Selected");
        editBtn.addActionListener(e -> handleEditSelected());

        JButton restockBtn = new JButton("Restock Selected");
        restockBtn.addActionListener(e -> handleRestockSelected());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow.add(addBtn);
        buttonRow.add(editBtn);
        buttonRow.add(restockBtn);

        table.setRowHeight(26);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
    }

    /** Reloads the table from the database. Call after any add/edit/restock. */
    public void refresh() {
        model.setRowCount(0);
        try {
            List<Product> products = productDAO.findAllActive();
            for (Product p : products) {
                boolean low = p.getStockQty() <= p.getLowStockThreshold();
                model.addRow(new Object[]{
                        p.getId(),
                        p.getBarcode(),
                        p.getName(),
                        p.getUnit(),
                        String.format("₱%.2f", p.getCostPrice()),
                        String.format("₱%.2f", p.getSellPrice()),
                        p.getStockQty(),
                        low ? "⚠ LOW" : ""
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load products: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddProduct() {
        JTextField barcodeF = new JTextField();
        JTextField nameF = new JTextField();
        JTextField unitF = new JTextField("pc");
        JTextField costF = new JTextField("0.00");
        JTextField priceF = new JTextField("0.00");
        JTextField stockF = new JTextField("0");
        JTextField thresholdF = new JTextField("5");

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Barcode:")); form.add(barcodeF);
        form.add(new JLabel("Name:")); form.add(nameF);
        form.add(new JLabel("Unit:")); form.add(unitF);
        form.add(new JLabel("Cost Price:")); form.add(costF);
        form.add(new JLabel("Sell Price:")); form.add(priceF);
        form.add(new JLabel("Stock Qty:")); form.add(stockF);
        form.add(new JLabel("Low Stock Threshold:")); form.add(thresholdF);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Product",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        if (nameF.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required", "Invalid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Product p = new Product(
                    null,
                    barcodeF.getText().trim(),
                    nameF.getText().trim(),
                    unitF.getText().trim(),
                    Double.parseDouble(costF.getText().trim()),
                    Double.parseDouble(priceF.getText().trim()),
                    Integer.parseInt(stockF.getText().trim()),
                    Integer.parseInt(thresholdF.getText().trim()),
                    null,
                    true
            );
            productDAO.save(p);
            refresh();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Cost, price, stock, and threshold must be numbers",
                    "Invalid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to save product: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRestockSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = ((Number) model.getValueAt(row, 0)).longValue();
        String name = (String) model.getValueAt(row, 2);

        String qtyStr = JOptionPane.showInputDialog(this, "Restock qty for " + name + ":", "0");
        if (qtyStr == null) return;

        try {
            int qty = Integer.parseInt(qtyStr.trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Qty must be positive", "Invalid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            productDAO.restock(id, qty);
            refresh();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Qty must be a number", "Invalid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to restock: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleEditSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long id = ((Number) model.getValueAt(row, 0)).longValue();

        try {
            Product p = productDAO.findById(id);
            if (p == null) {
                JOptionPane.showMessageDialog(this, "Product not found", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JTextField barcodeF = new JTextField(p.getBarcode());
            JTextField nameF = new JTextField(p.getName());
            JTextField unitF = new JTextField(p.getUnit());
            JTextField costF = new JTextField(String.valueOf(p.getCostPrice()));
            JTextField priceF = new JTextField(String.valueOf(p.getSellPrice()));
            JTextField stockF = new JTextField(String.valueOf(p.getStockQty()));
            JTextField thresholdF = new JTextField(String.valueOf(p.getLowStockThreshold()));

            JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
            form.add(new JLabel("Barcode:")); form.add(barcodeF);
            form.add(new JLabel("Name:")); form.add(nameF);
            form.add(new JLabel("Unit:")); form.add(unitF);
            form.add(new JLabel("Cost Price:")); form.add(costF);
            form.add(new JLabel("Sell Price:")); form.add(priceF);
            form.add(new JLabel("Stock Qty:")); form.add(stockF);
            form.add(new JLabel("Low Stock Threshold:")); form.add(thresholdF);

            int result = JOptionPane.showConfirmDialog(this, form, "Edit Product",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            if (nameF.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name is required", "Invalid", JOptionPane.WARNING_MESSAGE);
                return;
            }

            p.setBarcode(barcodeF.getText().trim());
            p.setName(nameF.getText().trim());
            p.setUnit(unitF.getText().trim());
            p.setCostPrice(Double.parseDouble(costF.getText().trim()));
            p.setSellPrice(Double.parseDouble(priceF.getText().trim()));
            p.setStockQty(Integer.parseInt(stockF.getText().trim()));
            p.setLowStockThreshold(Integer.parseInt(thresholdF.getText().trim()));

            productDAO.update(p);
            refresh();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Cost, price, stock, and threshold must be numbers",
                    "Invalid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to update product: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}