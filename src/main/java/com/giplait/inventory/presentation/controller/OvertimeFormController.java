package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class OvertimeFormController {

    @FXML private ComboBox<String> employeeCombo;
    @FXML private DatePicker overtimeDatePicker;
    @FXML private TextField hoursField;
    @FXML private ComboBox<String> rateCombo;
    @FXML private TextArea reasonArea;
    @FXML private Label errorLabel;

    private Runnable onSaveCallback;

    @FXML
    public void initialize() {
        employeeCombo.getItems().addAll(
                "Ahmed Benali (RECEPTION)",
                "Fatima Zohra (LABORATOIRE)",
                "Karim Mansouri (SMP)",
                "Mohamed Slimani (PRODUCTION)"
        );

        rateCombo.getItems().addAll("1.25", "1.5", "2.0");
        rateCombo.setValue("1.5");
        overtimeDatePicker.setValue(LocalDate.now());
    }

    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }

    @FXML
    private void handleSave() {
        if (employeeCombo.getValue() == null) {
            errorLabel.setText("Veuillez sélectionner un employé");
            errorLabel.setVisible(true);
            return;
        }

        if (hoursField.getText().trim().isEmpty()) {
            errorLabel.setText("Veuillez saisir le nombre d'heures");
            errorLabel.setVisible(true);
            return;
        }

        try {
            double hours = Double.parseDouble(hoursField.getText().trim());
            if (hours <= 0) {
                errorLabel.setText("Les heures doivent être positives");
                errorLabel.setVisible(true);
                return;
            }

            AlertUtil.showInfo("Heures supplémentaires",
                    "Déclaration enregistrée !\n\n" +
                            "Employé: " + employeeCombo.getValue() + "\n" +
                            "Heures: " + hours + "h (taux: " + rateCombo.getValue() + ")\n" +
                            "Statut: EN ATTENTE (validation requise)");

            if (onSaveCallback != null) {
                onSaveCallback.run();
            }

            closeWindow();

        } catch (NumberFormatException e) {
            errorLabel.setText("Nombre d'heures invalide");
            errorLabel.setVisible(true);
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) employeeCombo.getScene().getWindow()).close();
    }
}