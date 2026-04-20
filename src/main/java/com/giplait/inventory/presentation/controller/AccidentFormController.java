package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AccidentFormController {

    // --- FXML Bindings ---
    @FXML private Label declarationNumberLabel;
    @FXML private Label dateTimeLabel;
    @FXML private ComboBox<String> employeeCombo;
    @FXML private TextField locationField;
    @FXML private TextField witnessField;
    @FXML private TextArea descriptionArea;

    @FXML private TableView<InjuryVO> injuriesTable;
    @FXML private TableColumn<InjuryVO, String> colBodyPart;
    @FXML private TableColumn<InjuryVO, String> colInjuryType;
    @FXML private TableColumn<InjuryVO, String> colSeverity;
    @FXML private TableColumn<InjuryVO, Void> colActions;

    @FXML private ComboBox<String> bodyPartCombo;
    @FXML private ComboBox<String> injuryTypeCombo;
    @FXML private ComboBox<String> severityCombo;

    @FXML private RadioButton firstAidRadio;
    @FXML private RadioButton hospitalRadio;
    @FXML private RadioButton noneRadio;
    @FXML private ToggleGroup medicalGroup;

    // Updated to Spinner as per the ERP FXML
    @FXML private Spinner<Integer> daysLostSpinner;
    @FXML private TextArea correctiveActionsArea;
    @FXML private Label errorLabel;

    private final ObservableList<InjuryVO> injuriesList = FXCollections.observableArrayList();
    private Runnable onSaveCallback;

    @FXML
    public void initialize() {
        // Init Labels
        generateDeclarationNumber();
        dateTimeLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));

        // Fill ComboBoxes (In a real ERP, these would come from a Database/Service)
        loadStaticData();

        // Setup Spinner (ValueFactory is required for Spinners)
        daysLostSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 365, 0));

        // Setup Table
        setupInjuriesTable();
    }

    private void loadStaticData() {
        employeeCombo.setItems(FXCollections.observableArrayList(
                "Ahmed Benali (RECEPTION)",
                "Fatima Zohra (LABORATOIRE)",
                "Karim Mansouri (SMP)",
                "Mohamed Slimani (PRODUCTION)"
        ));

        bodyPartCombo.setItems(FXCollections.observableArrayList("Tête", "Cou", "Épaule", "Bras", "Main", "Doigt", "Dos", "Jambe", "Pied"));
        injuryTypeCombo.setItems(FXCollections.observableArrayList("Coupure", "Brûlure", "Fracture", "Entorse", "Contusion", "Écrasement", "Autre"));

        // Severity combo usually exists in the Add Injury form
        if (severityCombo != null) {
            severityCombo.setItems(FXCollections.observableArrayList("Mineure", "Modérée", "Grave", "Critique"));
            severityCombo.setValue("Mineure");
        }
    }

    private void generateDeclarationNumber() {
        String number = "ACC-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" +
                String.format("%03d", (int)(Math.random() * 1000));
        declarationNumberLabel.setText(number);
    }

    private void setupInjuriesTable() {
        colBodyPart.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBodyPart()));
        colInjuryType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getInjuryType()));
        colSeverity.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSeverity()));

        // Professional Action Column with "Delete" button
        colActions.setCellFactory(tc -> new TableCell<InjuryVO, Void>() {
            private final Button removeBtn = new Button("🗑");
            {
                removeBtn.getStyleClass().add("button-danger"); // Assuming you use a CSS file
                removeBtn.setStyle("-fx-background-color: #f8d7da; -fx-text-fill: #721c24; -fx-border-color: #f5c6cb; -fx-cursor: hand;");
                removeBtn.setOnAction(e -> {
                    InjuryVO item = getTableView().getItems().get(getIndex());
                    injuriesList.remove(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) setGraphic(null);
                else setGraphic(removeBtn);
            }
        });

        injuriesTable.setItems(injuriesList);
    }

    @FXML
    private void handleAddInjury() {
        String bodyPart = bodyPartCombo.getValue();
        String injuryType = injuryTypeCombo.getValue();
        String severity = (severityCombo != null) ? severityCombo.getValue() : "N/A";

        if (bodyPart == null || injuryType == null) {
            showError("Veuillez sélectionner la partie du corps et le type de lésion.");
            return;
        }

        injuriesList.add(new InjuryVO(bodyPart, injuryType, severity));

        // Reset inputs
        bodyPartCombo.setValue(null);
        injuryTypeCombo.setValue(null);
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleSubmit() {
        if (!validateForm()) return;

        // Data gathering for the backend
        String medicalCare = "Non spécifié";
        if (firstAidRadio.isSelected()) medicalCare = "Infirmerie";
        else if (hospitalRadio.isSelected()) medicalCare = "Hôpital";
        else if (noneRadio.isSelected()) medicalCare = "Aucun";

        int daysLost = daysLostSpinner.getValue();

        // Business Logic Simulation
        AlertUtil.showInfo("Succès", "Déclaration " + declarationNumberLabel.getText() + " transmise au service RH/HSE.");

        if (onSaveCallback != null) onSaveCallback.run();
        closeWindow();
    }

    private boolean validateForm() {
        if (employeeCombo.getValue() == null) return showError("Employé requis.");
        if (locationField.getText().isEmpty()) return showError("Lieu requis.");
        if (descriptionArea.getText().isEmpty()) return showError("Description requise.");
        if (injuriesList.isEmpty()) return showError("Veuillez ajouter au moins une blessure à la liste.");

        return true;
    }

    private boolean showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        return false;
    }

    @FXML private void handleSaveDraft() {
        AlertUtil.showInfo("Brouillon", "L'accident a été sauvegardé localement.");
        closeWindow();
    }

    @FXML private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) declarationNumberLabel.getScene().getWindow();
        stage.close();
    }

    public void setOnSaveCallback(Runnable onSaveCallback) {
        this.onSaveCallback = onSaveCallback;
    }

    /**
     * Inner Class: Injury Value Object
     */
    public static class InjuryVO {
        private final String bodyPart;
        private final String injuryType;
        private final String severity;

        public InjuryVO(String bodyPart, String injuryType, String severity) {
            this.bodyPart = bodyPart;
            this.injuryType = injuryType;
            this.severity = severity;
        }

        public String getBodyPart() { return bodyPart; }
        public String getInjuryType() { return injuryType; }
        public String getSeverity() { return severity; }
    }
}