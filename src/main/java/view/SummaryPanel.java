package view;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

import dao.ProductDAO;
import dao.SaleDAO;
import model.Product;

import service.ExportService;
import java.nio.file.Path;

public class SummaryPanel extends JPanel {

    private final SaleDAO saleDAO = new SaleDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final ExportService exportService = new ExportService();

    private final JLabel salesValue = new JLabel("₱0.00");
    private final JLabel cashValue = new JLabel("₱0.00");
    private final JLabel utangValue = new JLabel("₱0.00");
    private final DefaultListModel<String> lowStockModel = new DefaultListModel<>();

    public SummaryPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        statsPanel.add(buildStatCard("Today's Sales", salesValue));
        statsPanel.add(buildStatCard("Cash", cashValue));
        statsPanel.add(buildStatCard("Utang (Credit)", utangValue));

        JPanel lowStockPanel = new JPanel(new BorderLayout(5, 5));
        lowStockPanel.setBorder(BorderFactory.createTitledBorder("⚠ Low Stock Alerts"));
        lowStockPanel.add(new JScrollPane(new JList<>(lowStockModel)), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());

        JButton exportBtn = new JButton("Export Backup (CSV)");
        exportBtn.addActionListener(e -> handleExport());

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.add(exportBtn);
        topBar.add(refreshBtn);

        add(topBar, BorderLayout.PAGE_START);
        add(statsPanel, BorderLayout.NORTH);
        add(lowStockPanel, BorderLayout.CENTER);

        refresh();
    }

    /** Reloads all stats. Call whenever this tab is shown, or after any sale/payment/restock. */
    public void refresh() {
        try {
            salesValue.setText(String.format("₱%.2f", saleDAO.getTodaySalesTotal()));
            cashValue.setText(String.format("₱%.2f", saleDAO.getTodayCashTotal()));
            utangValue.setText(String.format("₱%.2f", saleDAO.getTodayUtangTotal()));
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load sales totals: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }

        lowStockModel.clear();
        try {
            List<Product> lowStock = productDAO.findLowStock();
            for (Product p : lowStock) {
                lowStockModel.addElement(p.getName() + " — " + p.getStockQty() + " " + p.getUnit() + " left");
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load low stock: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(12f));
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 24f));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void handleExport() {
        try {
            Path dir = exportService.exportAll();
            JOptionPane.showMessageDialog(this, "Backup saved to " + dir.toAbsolutePath(),
                    "Export Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Export failed: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}