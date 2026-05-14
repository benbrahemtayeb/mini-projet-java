package com.thinkgreen.dao;

import com.thinkgreen.model.EmissionFactor;
import com.thinkgreen.model.ReportItem;
import com.thinkgreen.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportItemDAO {

    private final Connection conn = DatabaseConnection.getInstance();
    public ReportItem save(ReportItem item, int reportId) throws SQLException {
        String sql = "INSERT INTO report_items (report_id, emission_factor_id, quantity, co2_amount) "
                   + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, reportId);
            ps.setInt(2, item.getEmissionFactor().getId());
            ps.setDouble(3, item.getQuantity());
            ps.setDouble(4, item.getCo2Amount());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) item.setId(keys.getInt(1));
            item.setReportId(reportId);
        }
        return item;
    }

    public List<ReportItem> findByReport(int reportId) throws SQLException {
        List<ReportItem> list = new ArrayList<>();
        String sql = "SELECT ri.*, ef.category, ef.label, ef.co2_per_unit, ef.unit "
                   + "FROM report_items ri "
                   + "JOIN emission_factors ef ON ri.emission_factor_id = ef.id "
                   + "WHERE ri.report_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reportId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                EmissionFactor ef = new EmissionFactor(
                    rs.getInt("emission_factor_id"),
                    rs.getString("category"),
                    rs.getString("label"),
                    rs.getDouble("co2_per_unit"),
                    rs.getString("unit")
                );
                ReportItem item = new ReportItem(ef, rs.getDouble("quantity"), rs.getDouble("co2_amount"));
                item.setId(rs.getInt("id"));
                item.setReportId(reportId);
                list.add(item);
            }
        }
        return list;
    }
}
