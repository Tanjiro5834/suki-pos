package view;

import javax.swing.*;
import model.Staff;

public class MainFrame extends JFrame {

    private Staff currentUser;

    public MainFrame() {
        setTitle("Suki - Point-Of-Sale System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);

        showLogin();
    }

    private void showLogin() {
        getContentPane().removeAll();
        add(new PinLoginPanel(this::onLoginSuccess));
        revalidate();
        repaint();
    }

    private void onLoginSuccess(Staff staff) {
        this.currentUser = staff;

        getContentPane().removeAll();

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(tabs.getFont().deriveFont(14f));

        tabs.addTab("  POS  ", new POSPanel(currentUser));
        tabs.addTab("  Inventory  ", new InventoryPanel());
        tabs.addTab("  Utang  ", new UtangPanel());
        tabs.addTab("  Summary  ", new SummaryPanel());

        add(tabs);
        revalidate();
        repaint();
    }

    public Staff getCurrentUser() {
        return currentUser;
    }
}