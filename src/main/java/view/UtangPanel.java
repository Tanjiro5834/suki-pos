/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
 
public class UtangPanel extends JPanel {
 
    public UtangPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
 
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonRow.add(new JButton("Add Customer"));
        buttonRow.add(new JButton("Record Payment"));
 
        add(buttonRow, BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
    }
 
    private JScrollPane buildTable() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Name", "Contact", "Balance"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        model.addRow(new Object[]{1, "Aling Nena", "0917-123-4567", "₱340.00"});
        model.addRow(new Object[]{2, "Mang Tomas", "0918-555-2233", "₱0.00"});
        model.addRow(new Object[]{3, "Kuya Ronnie", "", "₱1,250.00"});
 
        JTable table = new JTable(model);
        table.setRowHeight(26);
        return new JScrollPane(table);
    }
}