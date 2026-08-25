package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Staff;
import util.DBUtil;

public class StaffDAO {

    public Long save(Staff staff) throws SQLException {
        String sql = "INSERT INTO staff (name, pin_hash, role, is_active) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, staff.getName());
            ps.setString(2, staff.getPinHash());
            ps.setString(3, staff.getRole());
            ps.setBoolean(4, staff.isActive());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    Long id = keys.getLong(1);
                    staff.setId(id);
                    return id;
                }
            }
        }
        return null;
    }

    public List<Staff> findAllActive() throws SQLException {
        List<Staff> staff = new ArrayList<>();
        String sql = "SELECT * FROM staff WHERE is_active = 1";
        try (PreparedStatement ps = DBUtil.getConnection().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                staff.add(mapRow(rs));
            }
        }
        return staff;
    }

    private Staff mapRow(ResultSet rs) throws SQLException {
        return new Staff(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("pin_hash"),
            rs.getString("role"),
            rs.getInt("is_active") == 1
        );
    }
}