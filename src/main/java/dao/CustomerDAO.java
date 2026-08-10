package dao;
import java.util.List;
import java.util.ArrayList;
import java.sql.*;
import util.DBUtil;
import model.Customer;

public class CustomerDAO {
    public Long save(Customer c){
        String sql = "INSERT INTO customer (name, contact) VALUES (?, ?)";
        try(PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, c.getName());
            ps.setString(2, c.getContact());
            ps.executeUpdate();
            
            try(ResultSet keys = ps.getGeneratedKeys()){
                if(keys.next()){
                    Long id = keys.getLong(1);
                    c.setId(id);
                    return id;
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }
    
    public double getCurrentBalance(Long customerId) {
        String sql = """
            SELECT COALESCE(
                (SELECT balance_after FROM utang_ledger
                 WHERE customer_id = ?
                 ORDER BY id DESC LIMIT 1),
                0
            ) AS balance
            """;
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql)) {
            ps.setLong(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble("balance");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    
    public List<Customer> findAllWithBalance(){
        List<Customer> customers = new ArrayList<>();
        String sql = """
            SELECT c.id, c.name, c.contact,
                COALESCE(
                    (SELECT balance_after FROM utang_ledger
                    WHERE customer_id = c.id
                    ORDER BY id DESC LIMIT 1),
                    0
                ) AS balance
            FROM customer c
            ORDER BY c.name
            """;
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Customer c = new Customer();
                c.setId(rs.getLong("id"));
                c.setName(rs.getString("name"));
                c.setContact(rs.getString("contact"));
                c.setBalance(rs.getDouble("balance"));
                customers.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }
}
