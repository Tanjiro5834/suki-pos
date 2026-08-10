/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import javax.swing.*;
import java.awt.*;
 
public class SummaryPanel extends JPanel {
 
    public SummaryPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
 
        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.add(buildStatCard("Today's Sales", "₱1,845.00"));
        statsPanel.add(buildStatCard("Cash", "₱1,505.00"));
        statsPanel.add(buildStatCard("Utang (Credit)", "₱340.00"));
 
        JPanel lowStockPanel = new JPanel(new BorderLayout(5, 5));
        lowStockPanel.setBorder(BorderFactory.createTitledBorder("⚠ Low Stock Alerts"));
        DefaultListModel<String> listModel = new DefaultListModel<>();
        listModel.addElement("Lucky Me Pancit Canton — 3 pc left");
        listModel.addElement("Rice (Sinandomeng) — 1 kg left");
        lowStockPanel.add(new JScrollPane(new JList<>(listModel)), BorderLayout.CENTER);
 
        add(statsPanel, BorderLayout.NORTH);
        add(lowStockPanel, BorderLayout.CENTER);
    }
 
    private JPanel buildStatCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(12f));
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 24f));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
}