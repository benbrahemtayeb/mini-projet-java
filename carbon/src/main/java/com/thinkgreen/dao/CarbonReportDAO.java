package com.thinkgreen.dao;

import com.thinkgreen.model.CarbonReport;
import com.thinkgreen.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CarbonReportDAO {

    private final Connection conn = DatabaseConnection.getInstance();
    public CarbonReport save(CarbonReport report) throws SQLException {
        String sql = "INSERT INTO carbon_reports (user_id, report_date, total_co2, transport_co2, food_co2, energy_co2) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, report.getUserId());
            ps.setDate(2, Date.valueOf(report.getReportDate()));
            ps.setDouble(3, report.getTotalCo2());
            ps.setDouble(4, report.getTransportCo2());
            ps.setDouble(5, report.getFoodCo2());
            ps.setDouble(6, report.getEnergyCo2());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) {
                report.setId(keys.getInt(1));
            } else {
                throw new SQLException("Échec de l'insertion du rapport : aucun ID généré par la base.");
            }
        }
        return report;
    }

    public List<CarbonReport> findByUser(int userId) throws SQLException {
        List<CarbonReport> list = new ArrayList<>();
        String sql = "SELECT * FROM carbon_reports WHERE user_id = ? ORDER BY report_date DESC, id DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Optional<CarbonReport> findById(int id) throws SQLException {
        String sql = "SELECT * FROM carbon_reports WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM carbon_reports WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private CarbonReport mapRow(ResultSet rs) throws SQLException {
        return new CarbonReport(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getDate("report_date").toLocalDate(),
            rs.getDouble("total_co2"),
            rs.getDouble("transport_co2"),
            rs.getDouble("food_co2"),
            rs.getDouble("energy_co2")
        );
    }
}
