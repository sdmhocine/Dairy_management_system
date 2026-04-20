package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LossDeclarationController {

    @FXML private Label declarationNumberLabel;
    @FXML private Label dateLabel;
    @FXML private Label declaredByLabel;
    @FXML private ComboBox<String> lossTypeCombo;
    @FXML private ComboBox<String> departmentCombo;
    @FXML private TextField locationField;

    @FXML private TableView<LostItemVO> itemsTable;
    @FXML private TableColumn<LostItemVO, String> colSku;
    @FXML private TableColumn<LostItemVO, String> colProduct;
    @FXML private TableColumn<LostItemVO, BigDecimal> colQuantity;
    @FXML private TableColumn<LostItemVO, String> colUnit;
    @FXML private TableColumn<LostItemVO, String> colBatch;
    @FXML private TableColumn<LostItemVO, BigDecimal> colUnitPrice;
    @FXML private TableColumn<LostItemVO, BigDecimal> colTotal;
    @FXML private TableColumn<LostItemVO, Void> colActions;

    @FXML private ComboBox<String> productCombo;
    @FXML private Label stockLabel;
    @FXML private TextField quantityField;
    @FXML private Label unitLabel;
    @FXML private TextField batchField;

    @FXML private ComboBox<String> causeCombo;
    @FXML private TextArea descriptionArea;

    @FXML private Label totalItemsLabel;
    @FXML private Label totalValueLabel;
    @FXML private Label errorLabel;

    private final ObservableList<LostItemVO> itemsList = FXCollections.observableArrayList();
    private Runnable onSaveCallback;

    @FXML
    public void initialize() {
        generateDeclarationNumber();
        dateLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        declaredByLabel.setText(SessionManager.getCurrentUserFullName());

        lossTypeCombo.getItems().addAll("Casse", "Perte", "Vol", "Péremption", "Détérioration", "Erreur inventaire");
        lossTypeCombo.setValue("Casse");

        departmentCombo.getItems().addAll("SMP", "PRODUCTION", "SPF", "RECEPTION", "LABORATOIRE");
        departmentCombo.setValue("SMP");

        causeCombo.getItems().addAll("Manutention", "Transport", "Stockage", "Défaut qualité", "Panne machine", "Erreur humaine", "Autre");
        causeCombo.setValue("Manutention");

        setupItemsTable();
        setupProductCombo();
    }

    private void generateDeclarationNumber() {
        String number = "PERTE-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" +
                String.format("%03d", (int)(Math.random() * 1000));
        declarationNumberLabel.setText(number);
    }

    private void setupItemsTable() {
        colSku.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSku()));
        colProduct.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProductName()));
        colQuantity.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getQuantity()));
        colUnit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUnit()));
        colBatch.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBatch()));
        colUnitPrice.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getUnitPrice()));
        colTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getTotal()));

        colActions.setCellFactory(tc -> new TableCell<LostItemVO, Void>() {
            private final Button removeBtn = new Button("🗑️");
            {
                removeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
                removeBtn.setOnAction(e -> {
                    LostItemVO item = getTableView().getItems().get(getIndex());
                    itemsList.remove(item);
                    updateSummary();
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : removeBtn);
            }
        });

        itemsTable.setItems(itemsList);
    }

    private void setupProductCombo() {
        productCombo.getItems().addAll(
                "MP-LAIT-CRU - Lait Cru",
                "MP-POUDRE-25 - Poudre de lait 25kg",
                "EMB-BOUT-1L - Bouteille 1L",
                "PF-LAIT-1L - Lait Pasteurisé 1L",
                "PF-YAOURT-NAT - Yaourt Nature"
        );

        productCombo.setOnAction(e -> {
            String selected = productCombo.getValue();
            if (selected != null) {
                if (selected.contains("Lait Cru")) {
                    stockLabel.setText("Stock: 15,000 L");
                    unitLabel.setText("L");
                } else if (selected.contains("Poudre")) {
                    stockLabel.setText("Stock: 2,500 KG");
                    unitLabel.setText("KG");
                } else {
                    stockLabel.setText("Stock: 50,000 PC");
                    unitLabel.setText("PC");
                }
            }
        });
    }

    public void setOnSaveCallback(Runnable callback) {
        this.onSaveCallback = callback;
    }

    @FXML
    private void handleAddItem() {
        String selected = productCombo.getValue();
        String qtyText = quantityField.getText();

        if (selected == null) {
            errorLabel.setText("Veuillez sélectionner un produit");
            errorLabel.setVisible(true);
            return;
        }

        if (qtyText.trim().isEmpty()) {
            errorLabel.setText("Veuillez saisir une quantité");
            errorLabel.setVisible(true);
            return;
        }

        try {
            BigDecimal quantity = new BigDecimal(qtyText);
            String[] parts = selected.split(" - ");
            String sku = parts[0];
            String name = parts[1];
            String unit = unitLabel.getText();
            String batch = batchField.getText().trim().isEmpty() ? "N/A" : batchField.getText().trim();
            BigDecimal unitPrice = unit.equals("L") ? new BigDecimal("50") :
                    (unit.equals("KG") ? new BigDecimal("450") : new BigDecimal("12.5"));

            itemsList.add(new LostItemVO(sku, name, quantity, unit, batch, unitPrice));

            productCombo.setValue(null);
            quantityField.clear();
            batchField.clear();
            stockLabel.setText("Stock: --");
            unitLabel.setText("");
            errorLabel.setVisible(false);

            updateSummary();

        } catch (NumberFormatException e) {
            errorLabel.setText("Quantité invalide");
            errorLabel.setVisible(true);
        }
    }

    private void updateSummary() {
        totalItemsLabel.setText(String.valueOf(itemsList.size()));
        BigDecimal total = itemsList.stream()
                .map(LostItemVO::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalValueLabel.setText(String.format("%,.2f DA", total));
    }

    @FXML
    private void handleSubmit() {
        if (itemsList.isEmpty()) {
            errorLabel.setText("Ajoutez au moins un article");
            errorLabel.setVisible(true);
            return;
        }

        if (descriptionArea.getText().trim().isEmpty()) {
            errorLabel.setText("Veuillez décrire les circonstances");
            errorLabel.setVisible(true);
            return;
        }

        BigDecimal total = itemsList.stream().map(LostItemVO::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);

        AlertUtil.showInfo("Perte déclarée",
                "Déclaration de perte N° " + declarationNumberLabel.getText() + " enregistrée !\n\n" +
                        "Type: " + lossTypeCombo.getValue() + "\n" +
                        "Articles: " + itemsList.size() + "\n" +
                        "Valeur totale: " + String.format("%,.2f DA", total) + "\n\n" +
                        "Le stock a été ajusté.");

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
        ((Stage) declarationNumberLabel.getScene().getWindow()).close();
    }

    public static class LostItemVO {
        private final String sku;
        private final String productName;
        private final BigDecimal quantity;
        private final String unit;
        private final String batch;
        private final BigDecimal unitPrice;

        public LostItemVO(String sku, String productName, BigDecimal quantity, String unit, String batch, BigDecimal unitPrice) {
            this.sku = sku;
            this.productName = productName;
            this.quantity = quantity;
            this.unit = unit;
            this.batch = batch;
            this.unitPrice = unitPrice;
        }

        public String getSku() { return sku; }
        public String getProductName() { return productName; }
        public BigDecimal getQuantity() { return quantity; }
        public String getUnit() { return unit; }
        public String getBatch() { return batch; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public BigDecimal getTotal() { return quantity.multiply(unitPrice); }
    }
}