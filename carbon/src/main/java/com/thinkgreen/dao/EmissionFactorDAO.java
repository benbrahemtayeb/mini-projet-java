package com.thinkgreen.dao;

import com.thinkgreen.model.EmissionFactor;
import com.thinkgreen.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmissionFactorDAO {

    private final Connection conn = DatabaseConnection.getInstance();

    public List<EmissionFactor> findAll() throws SQLException {
        List<EmissionFactor> list = new ArrayList<>();
        String sql = "SELECT * FROM emission_factors ORDER BY category, label";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<EmissionFactor> findByCategory(String category) throws SQLException {
        List<EmissionFactor> list = new ArrayList<>();
        String sql = "SELECT * FROM emission_factors WHERE category = ? ORDER BY label";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, category);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public void save(EmissionFactor ef) throws SQLException {
        String sql = "INSERT INTO emission_factors (category, label, co2_per_unit, unit) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ef.getCategory());
            ps.setString(2, ef.getLabel());
            ps.setDouble(3, ef.getCo2PerUnit());
            ps.setString(4, ef.getUnit());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) ef.setId(keys.getInt(1));
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM emission_factors WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public Optional<EmissionFactor> findById(int id) throws SQLException {
        String sql = "SELECT * FROM emission_factors WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    private EmissionFactor mapRow(ResultSet rs) throws SQLException {
        return new EmissionFactor(
            rs.getInt("id"),
            rs.getString("category"),
            rs.getString("label"),
            rs.getDouble("co2_per_unit"),
            rs.getString("unit")
        );
    }
}
