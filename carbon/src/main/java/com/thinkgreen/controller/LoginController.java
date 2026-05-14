package com.thinkgreen.controller;

import com.thinkgreen.model.User;
import com.thinkgreen.service.UserService;
import com.thinkgreen.util.SceneManager;
import com.thinkgreen.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;
public class LoginController {

    @FXML private TextField     emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private final UserService userService = new UserService();

    @FXML
    private void handleLogin() {
        try {
            User user = userService.authenticate(
                emailField.getText(),
                passwordField.getText()
            );
            Session.setCurrentUser(user);
            SceneManager.switchTo("dashboard");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (SQLException e) {
            showError("Erreur de connexion à la base : " + e.getMessage());
        }
    }

    @FXML
    private void goToRegister() {
        SceneManager.switchTo("register");
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }
}
