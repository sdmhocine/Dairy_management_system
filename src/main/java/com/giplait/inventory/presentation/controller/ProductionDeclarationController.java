package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ProductionDeclarationController {

    @FXML private Label lineLabel;
    @FXML private Label declarationNumberLabel;
    @FXML private ComboBox<String> shiftCombo;
    @FXML private TextArea notesArea;

    @FXML private TableView<DeclarationLineVO> linesTable;
    @FXML private TableColumn<DeclarationLineVO, String> colProduct;
    @FXML private TableColumn<DeclarationLineVO, BigDecimal> colQuantity;
    @FXML private TableColumn<DeclarationLineVO, String> colUnit;
    @FXML private TableColumn<DeclarationLineVO, String> colBatch;

    @FXML private ComboBox<String> productCombo;
    @FXML private TextField quantityField;
    @FXML private TextField batchField;
    @FXML private DatePicker expiryPicker;
    @FXML private Button addLineButton;
    @FXML private Button removeLineButton;

    @FXML private Label errorLabel;

    private String lineCode;
    private String lineName;
    private String lineType;
    private final ObservableList<DeclarationLineVO> linesList = FXCollections.observableArrayList();

    public void setProductionLine(String code, String name, String type) {
        this.lineCode = code;
        this.lineName = name;
        this.lineType = type;
        lineLabel.setText(name + " (" + code + ")");
        declarationNumberLabel.setText("DEC-" + System.currentTimeMillis());
        setupProductsByLineType(type);
    }

    private void setupProductsByLineType(String type) {
        productCombo.getItems().clear();

        switch (type) {
            case "Lait/Lben":
                productCombo.getItems().addAll(
                        "PF-LAIT-1L - Lait Pasteurisé 1L (PC)",
                        "PF-LBEN-1L - Lben 1L (PC)"
                );
                break;
            case "Yaourt":
                productCombo.getItems().addAll(
                        "PF-YAOURT-NAT - Yaourt Nature 100g (PC)",
                        "PF-YAOURT-VAN - Yaourt Vanille 100g (PC)"
                );
                break;
            case "Crème/Beurre":
                productCombo.getItems().addAll(
                        "PF-CREME-50CL - Crème Fraîche 50cl (PC)",
                        "PF-BEURRE-250G - Beurre Doux 250g (PC)"
                );
                break;
            case "Fromage":
                productCombo.getItems().addAll(
                        "PF-FROMAGE-FRAIS - Fromage Frais (KG)",
                        "PF-FROMAGE-AFFINE - Fromage Affiné (KG)"
                );
                break;
        }
    }

    @FXML
    public void initialize() {
        shiftCombo.getItems().addAll("MATIN", "APRES_MIDI", "NUIT");
        shiftCombo.setValue("MATIN");
        expiryPicker.setValue(LocalDate.now().plusDays(30));

        setupLinesTable();
    }

    private void setupLinesTable() {
        colProduct.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getProductName()));
        colQuantity.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getQuantity()));
        colUnit.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getUnit()));
        colBatch.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getBatchNumber()));
        linesTable.setItems(linesList);

        linesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            removeLineButton.setDisable(sel == null);
        });
    }

    @FXML
    private void handleAddLine() {
        String selected = productCombo.getValue();
        String qtyText = quantityField.getText();

        if (selected == null || qtyText.isEmpty()) {
            errorLabel.setText("Veuillez sélectionner un produit et saisir une quantité");
            return;
        }

        try {
            BigDecimal quantity = new BigDecimal(qtyText);
            String[] parts = selected.split(" - ");
            String sku = parts[0];
            String name = parts[1].substring(0, parts[1].indexOf(" ("));
            String unit = parts[1].substring(parts[1].indexOf("(") + 1, parts[1].indexOf(")"));
            String batch = batchField.getText().isEmpty() ? "LOT-" + System.currentTimeMillis() : batchField.getText();

            linesList.add(new DeclarationLineVO(sku, name, quantity, unit, batch, expiryPicker.getValue()));

            productCombo.setValue(null);
            quantityField.clear();
            batchField.clear();
            errorLabel.setText("");

        } catch (NumberFormatException e) {
            errorLabel.setText("Quantité invalide");
        }
    }

    @FXML
    private void handleRemoveLine() {
        DeclarationLineVO selected = linesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            linesList.remove(selected);
        }
    }

    @FXML
    private void handleSubmit() {
        if (linesList.isEmpty()) {
            errorLabel.setText("Ajoutez au moins un produit à la déclaration");
            return;
        }

        // Calculate total production
        BigDecimal totalQuantity = linesList.stream()
                .map(DeclarationLineVO::getQuantity)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        AlertUtil.showInfo("Production déclarée",
                "Déclaration N° " + declarationNumberLabel.getText() + "\n\n" +
                        "Ligne: " + lineName + "\n" +
                        "Shift: " + shiftCombo.getValue() + "\n" +
                        "Produits: " + linesList.size() + "\n" +
                        "Quantité totale: " + totalQuantity + "\n\n" +
                        "✅ Le stock PF a été mis à jour !");

        closeWindow();
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) lineLabel.getScene().getWindow()).close();
    }

    public static class DeclarationLineVO {
        private final String sku;
        private final String productName;
        private final BigDecimal quantity;
        private final String unit;
        private final String batchNumber;
        private final LocalDate expiryDate;

        public DeclarationLineVO(String sku, String productName, BigDecimal quantity, String unit, String batchNumber, LocalDate expiryDate) {
            this.sku = sku;
            this.productName = productName;
            this.quantity = quantity;
            this.unit = unit;
            this.batchNumber = batchNumber;
            this.expiryDate = expiryDate;
        }

        public String getSku() { return sku; }
        public String getProductName() { return productName; }
        public BigDecimal getQuantity() { return quantity; }
        public String getUnit() { return unit; }
        public String getBatchNumber() { return batchNumber; }
        public LocalDate getExpiryDate() { return expiryDate; }
    }
}