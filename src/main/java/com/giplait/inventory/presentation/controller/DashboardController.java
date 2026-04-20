package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.builder.DashboardBuilder;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DashboardController {

    @FXML private Label userLabel;
    @FXML private Label welcomeLabel;
    @FXML private Label roleLabel;
    @FXML private Label dateTimeLabel;
    @FXML private VBox dashboardContent;

    @FXML
    public void initialize() {
        showUserInfo();
        buildDashboard();
        startClock();
    }

    private void showUserInfo() {
        String name = SessionManager.getCurrentUserFullName();
        String role = SessionManager.getCurrentUserRole();
        userLabel.setText("👤 " + name);
        welcomeLabel.setText("Bonjour, " + name + " !");
        roleLabel.setText("Service: " + getRoleDisplayName(role));
    }

    private String getRoleDisplayName(String role) {
        return switch (role) {
            case "ADMIN" -> "Administration";
            case "RECEPTION" -> "Réception";
            case "LABORATOIRE" -> "Laboratoire";
            case "SMP" -> "Stock Matière Première";
            case "PRODUCTION" -> "Production";
            case "COMMERCIAL" -> "Commercial";
            case "ACHAT" -> "Achats";
            case "COMPTABILITE" -> "Comptabilité";
            case "SPF" -> "Stock Produits Finis";
            default -> role;
        };
    }

    private void startClock() {
        Timeline clock = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            dateTimeLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy | HH:mm")));
        }), new KeyFrame(Duration.seconds(1)));
        clock.setCycleCount(Animation.INDEFINITE);
        clock.play();
    }

    private void buildDashboard() {
        DashboardBuilder builder = new DashboardBuilder(this::openWindow);
        dashboardContent.getChildren().clear();
        dashboardContent.getChildren().addAll(builder.buildDashboard());
    }

    private void openWindow(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(getWindowTitle(fxmlPath));
            stage.setScene(new Scene(root, 1200, 750));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(dashboardContent.getScene().getWindow());
            stage.show();

        } catch (IOException e) {
            AlertUtil.showError("Erreur", "Impossible d'ouvrir: " + fxmlPath);
            e.printStackTrace();
        }
    }

    private String getWindowTitle(String fxmlPath) {
        if (fxmlPath.contains("employee")) return "Gestion des Employés";
        if (fxmlPath.contains("milk_reception")) return "Réception Lait Cru";
        if (fxmlPath.contains("goods_reception")) return "Réception Marchandises";
        if (fxmlPath.contains("lab")) return "Analyses Laboratoire";
        if (fxmlPath.contains("smp_validation")) return "Validation SMP";
        if (fxmlPath.contains("smp_stock")) return "Stock Matière Première";
        if (fxmlPath.contains("supply_request")) return "Demandes d'Approvisionnement";
        if (fxmlPath.contains("purchase_request")) return "Demande d'Achat";
        if (fxmlPath.contains("production_lines")) return "Lignes de Production";
        if (fxmlPath.contains("production_declaration")) return "Déclaration de Production";
        if (fxmlPath.contains("client")) return "Gestion des Clients";
        if (fxmlPath.contains("achat")) return "Service Achats";
        if (fxmlPath.contains("supplier")) return "Fournisseurs";
        if (fxmlPath.contains("comptabilite")) return "Comptabilité";
        if (fxmlPath.contains("spf")) return "Stock Produits Finis";
        return "GIPLAIT ERP";
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        try {
            Parent login = FXMLLoader.load(getClass().getResource("/com/giplait/fxml/login.fxml"));
            Stage stage = (Stage) dashboardContent.getScene().getWindow();
            stage.setScene(new Scene(login, 900, 600));
            stage.setTitle("GIPLAIT ERP - Connexion");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}