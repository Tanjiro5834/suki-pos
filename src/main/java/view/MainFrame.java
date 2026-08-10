/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

import javax.swing.*;
 
public class MainFrame extends JFrame {
 
    public MainFrame() {
        setTitle("Suki - Point-Of-Sale System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
 
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(14f));
 
        tabs.addTab("  POS  ", new POSPanel());
        tabs.addTab("  Inventory  ", new InventoryPanel());
        tabs.addTab("  Utang  ", new UtangPanel());
        tabs.addTab("  Summary  ", new SummaryPanel());
 
        add(tabs);
    }
}
 