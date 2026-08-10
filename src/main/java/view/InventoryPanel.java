/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
 
public class InventoryPanel extends JPanel {
 
    public InventoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
 
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow.add(new JButton("Add Product"));
        buttonRow.add(new JButton("Edit Selected"));
        buttonRow.add(new JButton("Restock Selected"));
 
        add(buttonRow, BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }
 
    private JScrollPane buildTable() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Barcode", "Name", "Unit", "Cost", "Price", "Stock", "Low Stock?"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        model.addRow(new Object[]{1, "4801981123456", "Coke 1.5L", "pc", "₱55.00", "₱75.00", 24, ""});
        model.addRow(new Object[]{2, "4800016151234", "Lucky Me Pancit Canton", "pc", "₱10.00", "₱15.00", 3, "⚠ LOW"});
        model.addRow(new Object[]{3, "4809012345678", "Piattos 85g", "pc", "₱25.00", "₱35.00", 12, ""});
        model.addRow(new Object[]{4, "", "Rice (Sinandomeng)", "kg", "₱48.00", "₱55.00", 1, "⚠ LOW"});
 
        JTable table = new JTable(model);
        table.setRowHeight(26);
        return new JScrollPane(table);
    }
}