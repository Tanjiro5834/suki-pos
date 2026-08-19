package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import dao.CustomerDAO;
import dao.SaleDAO;
import model.Customer;

import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class UtangPanel extends JPanel {

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final SaleDAO saleDAO = new SaleDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Name", "Contact", "Balance"}, 0) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(model);

    public UtangPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton addBtn = new JButton("Add Customer");
        addBtn.addActionListener(e -> handleAddCustomer());

        JButton paymentBtn = new JButton("Record Payment");
        paymentBtn.addActionListener(e -> handleRecordPayment());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow.add(addBtn);
        buttonRow.add(paymentBtn);

        table.setRowHeight(26);

        add(buttonRow, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        refresh();
    }

    /** Reloads the table from the database. Call after add customer / record payment / a sale. */
    public void refresh() {
        model.setRowCount(0);
        try {
            List<Customer> customers = customerDAO.findAllWithBalance();
            for (Customer c : customers) {
                model.addRow(new Object[]{
                        c.getId(),
                        c.getName(),
                        c.getContact() != null ? c.getContact() : "",
                        String.format("₱%.2f", c.getBalance())
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load customers: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddCustomer() {
        JTextField nameF = new JTextField();
        JTextField contactF = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("Name:")); form.add(nameF);
        form.add(new JLabel("Contact:")); form.add(contactF);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Customer",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        if (nameF.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required", "Invalid", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Customer c = new Customer();
            c.setName(nameF.getText().trim());
            c.setContact(contactF.getText().trim());
            customerDAO.save(c);
            refresh();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to save customer: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRecordPayment() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a customer first", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long customerId = ((Number) model.getValueAt(row, 0)).longValue();
        String name = (String) model.getValueAt(row, 1);

        String amountStr = JOptionPane.showInputDialog(this, "Payment amount for " + name + ":", "0.00");
        if (amountStr == null) return;

        try {
            double amount = Double.parseDouble(amountStr.trim());
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be positive", "Invalid", JOptionPane.WARNING_MESSAGE);
                return;
            }
            saleDAO.recordPayment(customerId, amount, "Payment via Utang tab");
            refresh();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Amount must be a number", "Invalid", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to record payment: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}