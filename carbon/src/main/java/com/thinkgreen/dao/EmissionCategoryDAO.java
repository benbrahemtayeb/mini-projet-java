package com.thinkgreen.dao;
import com.thinkgreen.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmissionCategoryDAO {

    private final Connection conn = DatabaseConnection.getInstance();

    public List<String> findAllNames() throws SQLException {
        List<String> list = new ArrayList<>();
        String sql = "SELECT name FROM emission_categories ORDER BY name";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(rs.getString("name"));
        }
        return list;
    }

    public boolean exists(String name) throws SQLException {
        String sql = "SELECT COUNT(*) FROM emission_categories WHERE name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.toUpperCase().trim());
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public void save(String name, String unit) throws SQLException {
        String sql = "INSERT INTO emission_categories (name, unit) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name.toUpperCase().trim());
            ps.setString(2, unit.trim());
            ps.executeUpdate();
        }
    }

    public void delete(String name) throws SQLException {
        String sqlFactors = "DELETE FROM emission_factors WHERE category = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlFactors)) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
        String sqlCat = "DELETE FROM emission_categories WHERE name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sqlCat)) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
    }
}
