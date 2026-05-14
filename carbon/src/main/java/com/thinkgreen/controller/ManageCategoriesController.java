package com.thinkgreen.controller;

import com.thinkgreen.model.EmissionFactor;
import com.thinkgreen.service.EmissionCategoryService;
import com.thinkgreen.util.SceneManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class ManageCategoriesController implements Initializable {

    // --- Category section ---
    @FXML private TextField catNameField;
    @FXML private TextField catUnitField;
    @FXML private Label     catStatusLabel;

    // --- Factor section ---
    @FXML private ComboBox<String> factorCategoryCombo;
    @FXML private TextField        factorLabelField;
    @FXML private TextField        factorCo2Field;
    @FXML private TextField        factorUnitField;
    @FXML private Label            factorStatusLabel;

    @FXML private ComboBox<String>                  filterCombo;
    @FXML private TableView<EmissionFactor>         factorsTable;
    @FXML private TableColumn<EmissionFactor, String> colCat;
    @FXML private TableColumn<EmissionFactor, String> colLabel;
    @FXML private TableColumn<EmissionFactor, String> colCo2;
    @FXML private TableColumn<EmissionFactor, String> colUnit;
    @FXML private Label                             tableStatusLabel;

    private final ObservableList<EmissionFactor> factorsList = FXCollections.observableArrayList();
    private final EmissionCategoryService catService = new EmissionCategoryService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colCat  .setCellValueFactory(new PropertyValueFactory<>("category"));
        colLabel.setCellValueFactory(new PropertyValueFactory<>("label"));
        colCo2  .setCellValueFactory(new PropertyValueFactory<>("co2PerUnit"));
        colUnit .setCellValueFactory(new PropertyValueFactory<>("unit"));
        factorsTable.setItems(factorsList);

        loadCategoriesInCombos();
        loadAllFactors();
    }


    private void loadCategoriesInCombos() {
        try {
            List<String> cats = catService.getAllCategoryNames();
            ObservableList<String> items = FXCollections.observableArrayList(cats);
            factorCategoryCombo.setItems(items);

            ObservableList<String> filterItems = FXCollections.observableArrayList("Toutes");
            filterItems.addAll(cats);
            filterCombo.setItems(filterItems);
            filterCombo.setValue("Toutes");
        } catch (SQLException e) {
            catStatusLabel.setText("Erreur chargement catégories : " + e.getMessage());
        }
    }

    private void loadAllFactors() {
        try {
            List<EmissionFactor> factors = catService.getAllFactors();
            factorsList.setAll(factors);
            tableStatusLabel.setText(factors.size() + " facteur(s) trouvé(s).");
        } catch (SQLException e) {
            tableStatusLabel.setText("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void addCategory() {
        try {
            catService.addCategory(catNameField.getText(), catUnitField.getText());
            catNameField.clear();
            catUnitField.clear();
            catStatusLabel.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
            catStatusLabel.setText("Catégorie créée avec succès.");
            loadCategoriesInCombos();
        } catch (IllegalArgumentException e) {
            showCatError(e.getMessage());
        } catch (SQLException e) {
            showCatError("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void addFactor() {
        try {
            EmissionFactor ef = catService.addFactor(
                factorCategoryCombo.getValue(),
                factorLabelField.getText(),
                factorCo2Field.getText(),
                factorUnitField.getText()
            );
            factorLabelField.clear();
            factorCo2Field.clear();
            factorUnitField.clear();
            factorStatusLabel.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
            factorStatusLabel.setText("Facteur \"" + ef.getLabel() + "\" ajouté.");
            loadAllFactors();
        } catch (IllegalArgumentException e) {
            showFactorError(e.getMessage());
        } catch (SQLException e) {
            showFactorError("Erreur : " + e.getMessage());
        }
    }

    @FXML
    private void deleteFactor() {
        EmissionFactor selected = factorsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            tableStatusLabel.setText("Sélectionnez un facteur à supprimer.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Supprimer \"" + selected.getLabel() + "\" ?",
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.YES) {
            try {
                catService.deleteFactor(selected.getId());
                loadAllFactors();
            } catch (SQLException e) {
                tableStatusLabel.setText("Erreur suppression : " + e.getMessage());
            }
        }
    }

    @FXML
    private void filterFactors() {
        String filter = filterCombo.getValue();
        if (filter == null || filter.equals("Toutes")) {
            loadAllFactors();
            return;
        }
        try {
            List<EmissionFactor> factors = catService.getFactorsByCategory(filter);
            factorsList.setAll(factors);
            tableStatusLabel.setText(factors.size() + " facteur(s) dans \"" + filter + "\".");
        } catch (SQLException e) {
            tableStatusLabel.setText("Erreur : " + e.getMessage());
        }
    }
    private void showCatError(String msg) {
        catStatusLabel.setStyle("-fx-text-fill: #C62828; -fx-font-weight: bold;");
        catStatusLabel.setText(msg);
    }

    private void showFactorError(String msg) {
        factorStatusLabel.setStyle("-fx-text-fill: #C62828; -fx-font-weight: bold;");
        factorStatusLabel.setText(msg);
    }
    @FXML private void goToDashboard() { SceneManager.switchTo("dashboard"); }
    @FXML private void goToNewReport() { SceneManager.switchTo("new_report"); }
    @FXML private void goToHistory()   { SceneManager.switchTo("history"); }
}
