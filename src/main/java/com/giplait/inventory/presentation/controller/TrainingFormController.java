package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class TrainingFormController {

    @FXML private ComboBox<String> employeeCombo;
    @FXML private TextField trainingNameField;
    @FXML private ComboBox<String> trainingTypeCombo;
    @FXML private DatePicker trainingDatePicker;
    @FXML private DatePicker expiryDatePicker;
    @FXML private TextField certificateField;
    @FXML private TextField providerField;
    @FXML private TextArea notesArea;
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

        trainingTypeCombo.getItems().addAll("HACCP", "ISO22000", "SECURITE", "MAINTENANCE", "QUALITE", "AUTRE");
        trainingDatePicker.setValue(LocalDate.now());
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

        if (trainingNameField.getText().trim().isEmpty()) {
            errorLabel.setText("Veuillez saisir le nom de la formation");
            errorLabel.setVisible(true);
            return;
        }

        if (trainingTypeCombo.getValue() == null) {
            errorLabel.setText("Veuillez sélectionner le type de formation");
            errorLabel.setVisible(true);
            return;
        }

        String expiryInfo = expiryDatePicker.getValue() != null ?
                "\nExpiration: " + expiryDatePicker.getValue() : "";

        AlertUtil.showInfo("Formation enregistrée",
                "Formation enregistrée avec succès !\n\n" +
                        "Employé: " + employeeCombo.getValue() + "\n" +
                        "Formation: " + trainingNameField.getText() + "\n" +
                        "Type: " + trainingTypeCombo.getValue() + "\n" +
                        "Date: " + trainingDatePicker.getValue() + expiryInfo);

        if (onSaveCallback != null) {
            onSaveCallback.run();
        }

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