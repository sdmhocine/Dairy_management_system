package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class LeaveRequestController {

    @FXML private ComboBox<String> employeeCombo;
    @FXML private ComboBox<String> leaveTypeCombo;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Label daysLabel;
    @FXML private Label balanceLabel;
    @FXML private TextArea reasonArea;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        employeeCombo.getItems().addAll(
                "Ahmed Benali (RECEPTION)",
                "Fatima Zohra (LABORATOIRE)",
                "Karim Mansouri (SMP)",
                "Mohamed Slimani (PRODUCTION)"
        );

        leaveTypeCombo.getItems().addAll("Congé payé", "Maladie", "Maternité", "Sans solde", "Autre");
        leaveTypeCombo.setValue("Congé payé");

        startDatePicker.setValue(LocalDate.now().plusDays(7));
        endDatePicker.setValue(LocalDate.now().plusDays(10));

        startDatePicker.setOnAction(e -> updateDays());
        endDatePicker.setOnAction(e -> updateDays());
        employeeCombo.setOnAction(e -> updateBalance());

        updateDays();
    }

    private void updateDays() {
        if (startDatePicker.getValue() != null && endDatePicker.getValue() != null) {
            long days = ChronoUnit.DAYS.between(startDatePicker.getValue(), endDatePicker.getValue()) + 1;
            daysLabel.setText(String.valueOf(days));
        }
    }

    private void updateBalance() {
        String selected = employeeCombo.getValue();
        if (selected != null) {
            if (selected.contains("Ahmed")) balanceLabel.setText("25.0 jours");
            else if (selected.contains("Fatima")) balanceLabel.setText("27.0 jours");
            else if (selected.contains("Karim")) balanceLabel.setText("30.0 jours");
            else if (selected.contains("Mohamed")) balanceLabel.setText("18.0 jours");
        }
    }

    @FXML
    private void handleSubmit() {
        if (employeeCombo.getValue() == null) {
            errorLabel.setText("Veuillez sélectionner un employé");
            errorLabel.setVisible(true);
            return;
        }

        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            errorLabel.setText("Veuillez sélectionner les dates");
            errorLabel.setVisible(true);
            return;
        }

        if (endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            errorLabel.setText("La date de fin doit être après la date de début");
            errorLabel.setVisible(true);
            return;
        }

        String requestNumber = "CP-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" +
                String.format("%03d", (int)(Math.random() * 1000));

        AlertUtil.showInfo("Demande envoyée",
                "Demande de congé N° " + requestNumber + " enregistrée !\n\n" +
                        "Employé: " + employeeCombo.getValue() + "\n" +
                        "Type: " + leaveTypeCombo.getValue() + "\n" +
                        "Période: " + startDatePicker.getValue().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                        " - " + endDatePicker.getValue().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n" +
                        "Jours: " + daysLabel.getText() + "\n" +
                        "Statut: EN ATTENTE");

        closeWindow();
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) employeeCombo.getScene().getWindow()).close();
    }
}