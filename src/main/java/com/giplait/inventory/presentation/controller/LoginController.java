package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.domain.model.User;
import com.giplait.inventory.infrastructure.persistence.dao.UserDAO;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.Optional;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label errorLabel;

    @FXML
    private Hyperlink createAccountLink;

    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        // Effacer l'erreur quand l'utilisateur tape
        usernameField.textProperty().addListener((obs, old, newVal) -> clearError());
        passwordField.textProperty().addListener((obs, old, newVal) -> clearError());

        // Action sur la touche Entrée
        passwordField.setOnAction(event -> handleLogin());
    }

    private int attemptCount = 0;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            AlertUtil.showError("Erreur", "Veuillez remplir tous les champs");
            return;
        }

        Optional<User> userOpt = userDAO.authenticate(username, password);

        if (userOpt.isPresent()) {
            attemptCount = 0;
            SessionManager.login(userOpt.get());
            openDashboard();
        } else {
            attemptCount++;
            String message = "Nom d'utilisateur ou mot de passe incorrect.";

            if (attemptCount >= 3) {
                message += "\n\n⚠️ Après " + attemptCount + " tentatives, votre compte pourrait être bloqué.";
            }

            AlertUtil.showError("Échec de connexion", message);
            passwordField.clear();
            usernameField.requestFocus();
        }
    }

    private void showError(String message) {
        // Afficher dans le label
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 13px; -fx-font-weight: bold;");

        // ✅ Afficher une popup d'alerte
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur de connexion");
        alert.setHeaderText("Identifiants incorrects");
        alert.setContentText(message + "\n\nVeuillez vérifier vos identifiants et réessayer.");
        alert.initStyle(StageStyle.UTILITY);
        alert.showAndWait();
    }

    private void clearError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleCreateAccount() {
        AlertUtil.showInfo("Création de compte",
                "Veuillez contacter l'administrateur pour créer un compte.");
    }

    private void openDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1280, 800));
            stage.setTitle("GIPLAIT Saïda - Gestion d'Inventaire");
            stage.setMaximized(true);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur", "Impossible de charger le tableau de bord");
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) loginButton.getScene().getWindow();
        stage.close();
    }
}