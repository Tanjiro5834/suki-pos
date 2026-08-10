package dao;
import java.util.List;
import java.util.ArrayList;
import java.sql.*;
import util.DBUtil;
import model.Product;

public class ProductDAO {
    public Long save(Product product){
        String sql = "INSERT INTO product (barcode, name, unit, cost_price, sell_price, stock_qty, low_stock_threshold, is_active) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, product.getBarcode());
            ps.setString(2, product.getName());
            ps.setString(3, product.getUnit());
            ps.setDouble(4, product.getCostPrice());
            ps.setDouble(5, product.getSellPrice());
            ps.setInt(6, product.getStockQty());
            ps.setInt(7, product.getLowStockThreshold());
            ps.setBoolean(8, product.isActive());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    Long newId = keys.getLong(1);
                    product.setId(newId);
                    return newId;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean update(Product product){
        String sql = "UPDATE product SET barcode = ?, name = ?, unit = ?, cost_price = ?, sell_price = ?, " +
                     "stock_qty = ?, low_stock_threshold = ?, is_active = ? WHERE id = ?";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, product.getBarcode());
            ps.setString(2, product.getName());
            ps.setString(3, product.getUnit());
            ps.setDouble(4, product.getCostPrice());
            ps.setDouble(5, product.getSellPrice());
            ps.setInt(6, product.getStockQty());
            ps.setInt(7, product.getLowStockThreshold());
            ps.setBoolean(8, product.isActive());
            ps.setLong(9, product.getId());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public Product findByBarcode(String barcode){
        String sql = "SELECT * FROM product WHERE barcode = ?";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, barcode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Product> findAllActive(){
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM product WHERE is_active = 1";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product product = new Product(
                    rs.getLong("id"),
                    rs.getString("barcode"),
                    rs.getString("name"),
                    rs.getString("unit"),
                    rs.getDouble("cost_price"),
                    rs.getDouble("sell_price"),
                    rs.getInt("stock_qty"),
                    rs.getInt("low_stock_threshold"),
                    rs.getString("created_at"),
                    rs.getInt("is_active") == 1
                );
                products.add(product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public List<Product> searchByName(String name){
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM product WHERE name LIKE ?";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql)) {
            ps.setString(1, "%" + name + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    products.add(new Product(
                        rs.getLong("id"),
                        rs.getString("barcode"),
                        rs.getString("name"),
                        rs.getString("unit"),
                        rs.getDouble("cost_price"),
                        rs.getDouble("sell_price"),
                        rs.getInt("stock_qty"),
                        rs.getInt("low_stock_threshold"),
                        rs.getString("created_at"),
                        rs.getInt("is_active") == 1
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    public List<Product> findLowStock(){
        List<Product> lowStockProducts = new ArrayList<>();
        String sql = "SELECT * FROM product WHERE stock_qty <= low_stock_threshold";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lowStockProducts.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lowStockProducts;
    }

    public int decrementStock(Long id, int qty){
        String sql = "UPDATE product SET stock_qty = stock_qty - ? " +
                     "WHERE id = ? AND stock_qty >= ?";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setLong(2, id);
            ps.setInt(3, qty);

            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int restock(Long id, int qty){
        String sql = "UPDATE product SET stock_qty = stock_qty + ? WHERE id = ?";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setLong(2, id);

            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
            rs.getLong("id"), 
            rs.getString("barcode"), 
            rs.getString("name"),
            rs.getString("unit"),
            rs.getDouble("cost_price"),
            rs.getDouble("sell_price"),
            rs.getInt("stock_qty"),
            rs.getInt("low_stock_threshold"),
            rs.getString("created_at"),
            rs.getInt("is_active") == 1
        );
    }
}
