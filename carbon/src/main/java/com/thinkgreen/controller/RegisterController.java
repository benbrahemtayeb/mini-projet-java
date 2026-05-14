package com.thinkgreen.controller;

import com.thinkgreen.service.UserService;
import com.thinkgreen.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;
public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorLabel;
    @FXML private Label successLabel;

    private final UserService userService = new UserService();

    @FXML
    private void handleRegister() {
        try {
            userService.register(
                usernameField.getText(),
                emailField.getText(),
                passwordField.getText(),
                confirmPasswordField.getText()
            );
            successLabel.setText("Compte créé ! Vous pouvez maintenant vous connecter.");
            successLabel.setVisible(true);
            errorLabel.setVisible(false);
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Erreur base de données : " + e.getMessage());
        }
    }

    @FXML
    private void goToLogin() {
        SceneManager.switchTo("login");
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        successLabel.setVisible(false);
    }
}
