package com.thinkgreen.controller;

import com.thinkgreen.model.CarbonReport;
import com.thinkgreen.service.CarbonReportService;
import com.thinkgreen.util.SceneManager;
import com.thinkgreen.util.Session;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    @FXML private Label   usernameLabel;
    @FXML private Label   totalCo2Label;
    @FXML private Label   reportCountLabel;
    @FXML private Label   avgCo2Label;
    @FXML private Label   noDataLabel;
    @FXML private Label   adviceLabel;
    @FXML private BarChart<String, Number> barChart;
    @FXML private PieChart pieChart;

    private final CarbonReportService reportService = new CarbonReportService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        usernameLabel.setText("Bonjour, " + Session.getCurrentUser().getUsername());
        loadDashboard();
    }

    private void loadDashboard() {
        try {
            List<CarbonReport> reports = reportService.getReportsForUser(Session.getCurrentUser().getId());
            reportCountLabel.setText(String.valueOf(reports.size()));
    
            if (reports.isEmpty()) {
                noDataLabel.setVisible(true);
                barChart.setVisible(false);
                pieChart.setVisible(false);
                totalCo2Label.setText("0.00 kg");
                avgCo2Label.setText("–");
                return;
            }
    
            noDataLabel.setVisible(false);
            barChart.setVisible(true);
            pieChart.setVisible(true);
            double totalTransport = reports.stream().mapToDouble(CarbonReport::getTransportCo2).sum();
            double totalFood = reports.stream().mapToDouble(CarbonReport::getFoodCo2).sum();
            double totalEnergy = reports.stream().mapToDouble(CarbonReport::getEnergyCo2).sum();
            double grandTotal  = reports.stream().mapToDouble(CarbonReport::getTotalCo2).sum();
    
            totalCo2Label.setText(String.format("%.2f kg CO2", grandTotal));
    
            double avg = reports.stream().mapToDouble(CarbonReport::getTotalCo2).average().orElse(0);
            avgCo2Label.setText(String.format("%.2f kg CO2", avg));
    
            buildBarChart(totalTransport, totalFood, totalEnergy);
            buildPieChart(totalTransport, totalFood, totalEnergy, grandTotal);
            adviceLabel.setText(reportService.buildAdvice(reports.get(0)));
    
        } catch (SQLException e) {
            noDataLabel.setText("Erreur : " + e.getMessage());
            noDataLabel.setVisible(true);
        }
    }
    
    private void buildBarChart(double transport, double food, double energy) {
        barChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        barChart.setLegendVisible(false);   
        series.getData().add(new XYChart.Data<>("Transport",    transport));
        series.getData().add(new XYChart.Data<>("Alimentation", food));
        series.getData().add(new XYChart.Data<>("Énergie",      energy));
        barChart.getData().add(series);
        javafx.application.Platform.runLater(() -> {
            String[] colors = {"#E53935", "#43A047", "#FB8C00"};
            for (int i = 0; i < series.getData().size(); i++) {
                XYChart.Data<String, Number> item = series.getData().get(i);
                if (item.getNode() != null) {
                    item.getNode().setStyle("-fx-bar-fill: " + colors[i] + ";");
                }
            }
        });
    }
    
    private void buildPieChart(double transport, double food, double energy, double total) {
        pieChart.getData().clear();
        if (total == 0) return;
        if (transport > 0) pieChart.getData().add(new PieChart.Data("Transport",    transport));
        if (food > 0)      pieChart.getData().add(new PieChart.Data("Alimentation", food));
        if (energy > 0)    pieChart.getData().add(new PieChart.Data("Énergie",      energy));
    }

    @FXML private void goToManageCategories() { SceneManager.switchTo("manage_categories"); }
    @FXML private void goToNewReport() { SceneManager.switchTo("new_report"); }
    @FXML private void goToHistory() { SceneManager.switchTo("history"); }

    @FXML
    private void logout() {
        Session.clear();
        SceneManager.switchTo("login");
    }
}
