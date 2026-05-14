package com.thinkgreen.service;

import com.thinkgreen.dao.CarbonReportDAO;
import com.thinkgreen.dao.ReportItemDAO;
import com.thinkgreen.model.CarbonReport;
import com.thinkgreen.model.EmissionFactor;
import com.thinkgreen.model.ReportItem;
import com.thinkgreen.model.emission.EmissionCategory;
import com.thinkgreen.util.DatabaseConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CarbonReportService {

    private final CarbonReportDAO reportDAO = new CarbonReportDAO();
    private final ReportItemDAO itemDAO= new ReportItemDAO();
    public List<CarbonReport> getReportsForUser(int userId) throws SQLException {
        return reportDAO.findByUser(userId);
    }
    public double calculateCo2(EmissionFactor factor, double quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("La quantité doit être un nombre positif.");
        EmissionCategory cat = factor.toCategory();
        return cat.calculateCO2(quantity);
    }

    public String getEcoTip(EmissionFactor factor) {
        return factor.toCategory().getEcoTip();
    }
    public CarbonReport saveReport(int userId, LocalDate date, List<ReportItem> items) throws SQLException {
        if (items == null || items.isEmpty())
            throw new IllegalArgumentException("Ajoutez au moins un item avant d'enregistrer.");
        if (date == null)
            throw new IllegalArgumentException("Sélectionnez une date.");

        List<ReportItem> itemsCopy = new ArrayList<>(items);

        CarbonReport report = new CarbonReport();
        report.setUserId(userId);
        report.setReportDate(date);
        report.setItems(itemsCopy);
        report.recalculate();

        Connection conn = DatabaseConnection.getInstance();
        try {
            conn.setAutoCommit(false);

            reportDAO.save(report);
            System.out.println("[DEBUG] Report saved, ID = " + report.getId());

            for (ReportItem item : itemsCopy) {
                itemDAO.save(item, report.getId());
                System.out.println("[DEBUG] Item saved: " + item.getEmissionFactor().getLabel()
                        + " | report_id = " + report.getId());
            }

            conn.commit();      
            System.out.println("[DEBUG] Transaction committed successfully.");

        } catch (SQLException e) {
            System.err.println("[ERROR] Save failed, rolling back: " + e.getMessage());
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            throw e;                 
        } finally {
            conn.setAutoCommit(true); 
        }

        return report;
    }

    public void deleteReport(int reportId) throws SQLException {
        reportDAO.delete(reportId);
    }
    public String buildAdvice(CarbonReport report) {
        double t = report.getTransportCo2();
        double f = report.getFoodCo2();
        double e = report.getEnergyCo2();

        if (t >= f && t >= e)
            return "Le transport est votre principale source d'émissions. Préférez les transports en commun ou le covoiturage.";
        else if (f >= t && f >= e)
            return "L'alimentation domine votre empreinte. Réduire la consommation de viande peut avoir un impact significatif.";
        else
            return "L'énergie représente la majorité de vos émissions. Pensez à baisser le chauffage et à éteindre les appareils en veille.";
    }
}
