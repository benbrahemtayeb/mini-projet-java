package com.thinkgreen.controller;

import com.thinkgreen.model.CarbonReport;
import com.thinkgreen.service.CarbonReportService;
import com.thinkgreen.util.SceneManager;
import com.thinkgreen.util.Session;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class HistoryController implements Initializable {

    @FXML private TableView<CarbonReport>           historyTable;
    @FXML private TableColumn<CarbonReport, String> colDate;
    @FXML private TableColumn<CarbonReport, String> colTotal;
    @FXML private TableColumn<CarbonReport, String> colTransport;
    @FXML private TableColumn<CarbonReport, String> colFood;
    @FXML private TableColumn<CarbonReport, String> colEnergy;
    @FXML private Label                             statusLabel;

    private final ObservableList<CarbonReport> reportsList = FXCollections.observableArrayList();
    private final CarbonReportService reportService = new CarbonReportService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colDate.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getReportDate().toString()));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.3f kg", d.getValue().getTotalCo2())));
        colTransport.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.3f kg", d.getValue().getTransportCo2())));
        colFood.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.3f kg", d.getValue().getFoodCo2())));
        colEnergy.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.3f kg", d.getValue().getEnergyCo2())));

        historyTable.setItems(reportsList);
        loadReports();
    }

    private void loadReports() {
        try {
            List<CarbonReport> reports = reportService.getReportsForUser(Session.getCurrentUser().getId());
            reportsList.setAll(reports);
            statusLabel.setText(reports.size() + " rapport(s) trouvé(s).");
        } catch (SQLException e) {
            statusLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void deleteSelected() {
        CarbonReport selected = historyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Sélectionnez un rapport à supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer le rapport du " + selected.getReportDate() + " ?",
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                reportService.deleteReport(selected.getId());
                loadReports();
            } catch (SQLException e) {
                statusLabel.setText("Erreur suppression : " + e.getMessage());
            }
        }
    }

    @FXML private void goToDashboard(){ SceneManager.switchTo("dashboard"); }
    @FXML private void goToNewReport() { SceneManager.switchTo("new_report"); }
    @FXML private void goToManageCategories() { SceneManager.switchTo("manage_categories"); }
}
