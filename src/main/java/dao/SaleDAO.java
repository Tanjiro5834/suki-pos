package dao;

import java.sql.*;
import java.util.List;
import model.CartItem;
import model.Sale;
import util.DBUtil;

public class SaleDAO {

    private final ProductDAO productDAO = new ProductDAO();

    public Sale checkout(List<CartItem> cart, String paymentType, Long customerId) {
        Connection connection = null;

        try {
            connection = DBUtil.getConnection();
            connection.setAutoCommit(false);

            double totalAmount = 0.0;
            for (CartItem item : cart) {
                totalAmount += item.getSubtotal();
            }

            String insertSaleSQL = "INSERT INTO sale (customer_id, total_amount, payment_type) VALUES (?, ?, ?)";
            Long saleId = null;

            try (PreparedStatement ps = connection.prepareStatement(insertSaleSQL, Statement.RETURN_GENERATED_KEYS)) {
                if (customerId != null) {
                    ps.setLong(1, customerId);
                } else {
                    ps.setNull(1, Types.BIGINT);
                }
                ps.setDouble(2, totalAmount);
                ps.setString(3, paymentType);
                
                int rowsAffected = ps.executeUpdate();
                if (rowsAffected == 0) {
                    throw new SQLException("Failed to create sale header.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        saleId = keys.getLong(1);
                    } else {
                        throw new SQLException("Failed to obtain sale ID.");
                    }
                }
            }

            String insertItemSQL = "INSERT INTO sale_item (sale_id, product_id, qty, price_at_sale, subtotal) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psItem = connection.prepareStatement(insertItemSQL)) {
                for (CartItem item : cart) {
                    Long productId = item.getProduct().getId();
                    int qty = item.getQty();
                    double priceAtSale = item.getProduct().getSellPrice();
                    double subtotal = item.getSubtotal();

                    psItem.setLong(1, saleId);
                    psItem.setLong(2, productId);
                    psItem.setInt(3, qty);
                    psItem.setDouble(4, priceAtSale);
                    psItem.setDouble(5, subtotal);
                    psItem.executeUpdate();

                    int updatedRows = productDAO.decrementStock(productId, qty);
                    if (updatedRows == 0) {
                        throw new SQLException("Insufficient stock for product ID: " + productId);
                    }
                }
            }

            if ("UTANG".equalsIgnoreCase(paymentType)) {
                if (customerId == null) {
                    throw new SQLException("Customer ID cannot be null for UTANG payment type.");
                }

                double prevBalance = getCurrentBalance(connection, customerId);
                double newBalance = prevBalance + totalAmount;

                String insertLedgerSQL = "INSERT INTO utang_ledger (customer_id, sale_id, amount, balance_after) VALUES (?, ?, ?, ?)";
                try (PreparedStatement psLedger = connection.prepareStatement(insertLedgerSQL)) {
                    psLedger.setLong(1, customerId);
                    psLedger.setLong(2, saleId);
                    psLedger.setDouble(3, totalAmount); 
                    psLedger.setDouble(4, newBalance);
                    psLedger.executeUpdate();
                }
            }
            connection.commit();

            int finalCustomerId = (customerId != null) ? customerId.intValue() : 0;
            Sale sale = new Sale(finalCustomerId, totalAmount, paymentType);
            sale.setId(saleId.intValue());
            return sale;

        } catch (SQLException e) {
            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return null;

        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public void recordPayment(Long customerId, double amount, String note) throws SQLException {
        Connection conn = DBUtil.getConnection();
        double prevBalance = getCurrentBalance(conn, customerId);
        double newBalance = prevBalance - amount;

        String sql = """
        INSERT INTO utang_ledger (customer_id, sale_id, amount, balance_after, note)
        VALUES (?, NULL, ?, ?, ?)
        """;

        try(PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setLong(1, customerId);
            ps.setDouble(2, -amount);
            ps.setDouble(3, newBalance);
            ps.setString(4, note);
            ps.executeUpdate();
        }catch(SQLException e){
            e.printStackTrace();
        }
    }

    public double getTodaySalesTotal() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0.0) FROM sale WHERE DATE(created_at) = date('now','localtime')";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public double getTodayCashTotal() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0.0) FROM sale WHERE payment_type = 'CASH' AND DATE(created_at) = date('now','localtime')";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public double getTodayUtangTotal() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0.0) FROM sale WHERE payment_type = 'UTANG' AND DATE(created_at) = date('now','localtime')";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    private double getCurrentBalance(Connection conn, Long customerId) throws SQLException {
        String sql = "SELECT balance_after FROM utang_ledger WHERE customer_id = ? ORDER BY id DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance_after");
                }
            }
        }
        return 0.0;
    }
}