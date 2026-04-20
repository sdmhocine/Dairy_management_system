package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SupplyRequestFormController {

    @FXML private Label lineLabel;
    @FXML private Label requestNumberLabel;
    @FXML private DatePicker requiredDatePicker;
    @FXML private ComboBox<String> shiftCombo;
    @FXML private TableView<RequestLineVO> linesTable;
    @FXML private TableColumn<RequestLineVO, String> colMaterial;
    @FXML private TableColumn<RequestLineVO, BigDecimal> colQuantity;
    @FXML private TableColumn<RequestLineVO, String> colUnit;
    @FXML private ComboBox<String> materialCombo;
    @FXML private TextField quantityField;
    @FXML private Label unitLabel;
    @FXML private Label stockLabel;
    @FXML private Label errorLabel;

    private final ObservableList<RequestLineVO> linesList = FXCollections.observableArrayList();

    public void setProductionLine(String code, String name) {
        lineLabel.setText(name + " (" + code + ")");
        requestNumberLabel.setText("DA-" + System.currentTimeMillis());
    }

    @FXML
    public void initialize() {
        requiredDatePicker.setValue(LocalDate.now().plusDays(1));
        shiftCombo.getItems().addAll("MATIN", "APRES_MIDI", "NUIT");
        shiftCombo.setValue("MATIN");

        colMaterial.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getMaterialName()));
        colQuantity.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getQuantity()));
        colUnit.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getUnit()));
        linesTable.setItems(linesList);

        materialCombo.getItems().addAll("MP-LAIT-CRU - Lait Cru (L)", "EMB-BOUT-1L - Bouteille 1L (PC)", "ING-FERMENT - Ferments (PC)");
        materialCombo.setOnAction(e -> {
            String selected = materialCombo.getValue();
            if (selected != null && selected.contains("(")) {
                unitLabel.setText(selected.substring(selected.indexOf("(") + 1, selected.indexOf(")")));
                stockLabel.setText("Stock disponible: 5000");
            }
        });
    }

    @FXML
    private void handleAddLine() {
        String selected = materialCombo.getValue();
        String qtyText = quantityField.getText();
        if (selected == null || qtyText.isEmpty()) {
            errorLabel.setText("Veuillez sélectionner une matière et saisir une quantité");
            errorLabel.setVisible(true);
            return;
        }
        try {
            BigDecimal quantity = new BigDecimal(qtyText);
            String name = selected.split(" - ")[1].split(" \\(")[0];
            String unit = unitLabel.getText();
            linesList.add(new RequestLineVO(name, quantity, unit));
            materialCombo.setValue(null);
            quantityField.clear();
            errorLabel.setVisible(false);
        } catch (NumberFormatException e) {
            errorLabel.setText("Quantité invalide");
            errorLabel.setVisible(true);
        }
    }

    @FXML
    private void handleSubmit() {
        if (linesList.isEmpty()) {
            errorLabel.setText("Ajoutez au moins un article");
            errorLabel.setVisible(true);
            return;
        }
        AlertUtil.showInfo("Demande créée", "Demande envoyée au service SMP pour validation.");
        closeWindow();
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) lineLabel.getScene().getWindow()).close();
    }

    public static class RequestLineVO {
        private final String materialName;
        private final BigDecimal quantity;
        private final String unit;
        public RequestLineVO(String materialName, BigDecimal quantity, String unit) {
            this.materialName = materialName; this.quantity = quantity; this.unit = unit;
        }
        public String getMaterialName() { return materialName; }
        public BigDecimal getQuantity() { return quantity; }
        public String getUnit() { return unit; }
    }
}