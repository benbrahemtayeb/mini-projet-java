package com.thinkgreen.controller;

import com.thinkgreen.model.EmissionFactor;
import com.thinkgreen.model.ReportItem;
import com.thinkgreen.service.CarbonReportService;
import com.thinkgreen.service.EmissionCategoryService;
import com.thinkgreen.util.SceneManager;
import com.thinkgreen.util.Session;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class NewReportController implements Initializable {
    @FXML private DatePicker datePicker;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private ComboBox<EmissionFactor> factorCombo;
    @FXML private TextField quantityField;
    @FXML private Label tipLabel;
    @FXML private Label totalLabel;
    @FXML private Label errorLabel;

    @FXML private TableView<ReportItem>           itemsTable;
    @FXML private TableColumn<ReportItem, String> colCategory;
    @FXML private TableColumn<ReportItem, String> colLabel;
    @FXML private TableColumn<ReportItem, String> colQuantity;
    @FXML private TableColumn<ReportItem, String> colCo2;

    private final ObservableList<ReportItem> itemsList = FXCollections.observableArrayList();

    private final CarbonReportService reportService = new CarbonReportService();
    private final EmissionCategoryService catService = new EmissionCategoryService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        datePicker.setValue(java.time.LocalDate.now());

        try {
            categoryCombo.setItems(FXCollections.observableArrayList(catService.getAllCategoryNames()));
        } catch (SQLException e) {
            categoryCombo.setItems(FXCollections.observableArrayList("TRANSPORT", "FOOD", "ENERGY", "WASTE"));
        }
        categoryCombo.setOnAction(e -> onCategoryChanged());

        colCategory.setCellValueFactory(new PropertyValueFactory<>("categoryDisplay"));
        colLabel.setCellValueFactory(new PropertyValueFactory<>("labelDisplay"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantityDisplay"));
        colCo2.setCellValueFactory(new PropertyValueFactory<>("co2Display"));
        itemsTable.setItems(itemsList);

        updateTotal();
    }

    private void onCategoryChanged() {
        String cat = categoryCombo.getValue();
        if (cat == null) return;
        try {
            List<EmissionFactor> factors = catService.getFactorsByCategory(cat);
            factorCombo.setItems(FXCollections.observableArrayList(factors));
            factorCombo.getSelectionModel().clearSelection();
            tipLabel.setText("");
        } catch (SQLException e) {
            showError("Erreur chargement facteurs : " + e.getMessage());
        }
    }

    @FXML
    private void onFactorSelected() {
        EmissionFactor ef = factorCombo.getValue();
        if (ef == null) return;
        tipLabel.setText("💡 " + reportService.getEcoTip(ef));
    }

    @FXML
    private void addItem() {
        EmissionFactor ef      = factorCombo.getValue();
        String         qtyText = quantityField.getText().trim();

        if (ef == null) { showError("Sélectionnez un facteur d'émission."); return; }

        double quantity;
        try {
            quantity = Double.parseDouble(qtyText.replace(",", "."));
        } catch (NumberFormatException e) {
            showError("Quantité invalide (nombre positif attendu).");
            return;
        }

        try {
            double co2 = reportService.calculateCo2(ef, quantity);
            itemsList.add(new ReportItem(ef, quantity, co2));
            quantityField.clear();
            errorLabel.setVisible(false);
            updateTotal();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void removeSelected() {
        ReportItem selected = itemsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            itemsList.remove(selected);
            updateTotal();
        }
    }

    @FXML
    private void saveReport() {
        try {
            reportService.saveReport(
                Session.getCurrentUser().getId(),
                datePicker.getValue(),
                new ArrayList<>(itemsList)
            );

            SceneManager.switchTo("dashboard");

        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Erreur sauvegarde : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateTotal() {
        double total = itemsList.stream().mapToDouble(ReportItem::getCo2Amount).sum();
        totalLabel.setText(String.format("Total : %.4f kg CO2", total));
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    @FXML private void cancel()               { SceneManager.switchTo("dashboard"); }
    @FXML private void goToHistory()          { SceneManager.switchTo("history"); }
    @FXML private void goToManageCategories() { SceneManager.switchTo("manage_categories"); }
}
