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
import java.util.function.Consumer;

public class PurchaseRequestFormController {

    @FXML private Label requestNumberLabel;
    @FXML private Label dateLabel;
    @FXML private Label requestedByLabel;
    @FXML private ComboBox<String> urgencyCombo;
    @FXML private TextField notesField;

    @FXML private TableView<RequestItemVO> itemsTable;
    @FXML private TableColumn<RequestItemVO, String> colItemMaterial;
    @FXML private TableColumn<RequestItemVO, BigDecimal> colItemCurrentStock;
    @FXML private TableColumn<RequestItemVO, BigDecimal> colItemMinStock;
    @FXML private TableColumn<RequestItemVO, BigDecimal> colItemQuantity;
    @FXML private TableColumn<RequestItemVO, String> colItemUnit;
    @FXML private TableColumn<RequestItemVO, Void> colItemActions;

    @FXML private ComboBox<String> materialCombo;
    @FXML private Label currentStockLabel;
    @FXML private Label minStockLabel;
    @FXML private TextField quantityField;

    @FXML private Label totalItemsLabel;
    @FXML private Label totalAmountLabel;
    @FXML private Label errorLabel;

    private final ObservableList<RequestItemVO> itemsList = FXCollections.observableArrayList();
    private Consumer<SmpStockController.PurchaseRequestVO> onSubmitCallback;

    public void setOnSubmitCallback(Consumer<SmpStockController.PurchaseRequestVO> callback) {
        this.onSubmitCallback = callback;
    }

    @FXML
    public void initialize() {
        setupForm();
        setupItemsTable();
        setupMaterialCombo();
        generateRequestNumber();
    }

    private void setupForm() {
        urgencyCombo.getItems().addAll("NORMAL", "URGENT", "TRÈS URGENT");
        urgencyCombo.setValue("NORMAL");
        dateLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        requestedByLabel.setText(SessionManager.getCurrentUserFullName() + " (SMP)");
    }

    private void generateRequestNumber() {
        String number = "DA-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd")) + "-" +
                String.format("%03d", (int)(Math.random() * 1000));
        requestNumberLabel.setText(number);
    }

    private void setupItemsTable() {
        colItemMaterial.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMaterialName()));
        colItemCurrentStock.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getCurrentStock()));
        colItemMinStock.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getMinStock()));
        colItemQuantity.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getQuantity()));
        colItemUnit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUnit()));

        colItemActions.setCellFactory(tc -> new TableCell<RequestItemVO, Void>() {
            private final Button removeBtn = new Button("🗑️");
            {
                removeBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
                removeBtn.setOnAction(e -> {
                    RequestItemVO item = getTableView().getItems().get(getIndex());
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

    private void setupMaterialCombo() {
        materialCombo.getItems().addAll(
                "MP-POUDRE-25 - Poudre de Lait 25kg (Stock: 800 KG, Min: 1000 KG)",
                "EMB-CAPS-1L - Capsule Rouge 1L (Stock: 2000 PC, Min: 5000 PC)",
                "ING-AROME-VAN - Arôme Vanille (Stock: 20 L, Min: 5 L)"
        );

        materialCombo.setOnAction(e -> {
            String selected = materialCombo.getValue();
            if (selected != null && selected.contains("Stock: ")) {
                String stockPart = selected.substring(selected.indexOf("Stock: ") + 7);
                String stock = stockPart.substring(0, stockPart.indexOf(" "));
                String unit = stockPart.substring(stockPart.indexOf(" ") + 1, stockPart.indexOf(","));
                currentStockLabel.setText("Stock: " + stock + " " + unit);

                String minPart = selected.substring(selected.indexOf("Min: ") + 5);
                String min = minPart.substring(0, minPart.indexOf(" ")).replace(")", "");
                minStockLabel.setText("Min: " + min);
            }
        });
    }

    @FXML
    private void handleAddItem() {
        String selected = materialCombo.getValue();
        String qtyText = quantityField.getText();

        if (selected == null) {
            errorLabel.setText("Veuillez sélectionner une matière première");
            errorLabel.setVisible(true);
            return;
        }

        if (qtyText == null || qtyText.isEmpty()) {
            errorLabel.setText("Veuillez saisir une quantité");
            errorLabel.setVisible(true);
            return;
        }

        try {
            BigDecimal quantity = new BigDecimal(qtyText);
            String[] parts = selected.split(" - ");
            String sku = parts[0];
            String name = parts[1].substring(0, parts[1].indexOf(" ("));

            for (RequestItemVO item : itemsList) {
                if (item.getSku().equals(sku)) {
                    errorLabel.setText("Cet article est déjà dans la liste");
                    errorLabel.setVisible(true);
                    return;
                }
            }

            String stockStr = currentStockLabel.getText().replace("Stock: ", "").split(" ")[0];
            String minStr = minStockLabel.getText().replace("Min: ", "");
            String unit = currentStockLabel.getText().split(" ")[1];

            BigDecimal currentStock = new BigDecimal(stockStr);
            BigDecimal minStock = new BigDecimal(minStr);

            itemsList.add(new RequestItemVO(sku, name, currentStock, minStock, quantity, unit));

            materialCombo.setValue(null);
            quantityField.clear();
            currentStockLabel.setText("Stock: --");
            minStockLabel.setText("Min: --");
            errorLabel.setVisible(false);

            updateSummary();

        } catch (NumberFormatException e) {
            errorLabel.setText("Quantité invalide");
            errorLabel.setVisible(true);
        }
    }

    private void updateSummary() {
        totalItemsLabel.setText(String.valueOf(itemsList.size()));
        totalAmountLabel.setText("À estimer");
    }

    @FXML
    private void handleSaveDraft() {
        if (itemsList.isEmpty()) {
            errorLabel.setText("Ajoutez au moins un article");
            errorLabel.setVisible(true);
            return;
        }

        AlertUtil.showInfo("Brouillon sauvegardé",
                "Demande " + requestNumberLabel.getText() + " sauvegardée comme brouillon.\n\n" +
                        "Vous pourrez la modifier et l'envoyer plus tard.");

        closeWindow();
    }

    @FXML
    private void handleSubmit() {
        if (itemsList.isEmpty()) {
            errorLabel.setText("Ajoutez au moins un article");
            errorLabel.setVisible(true);
            return;
        }

        // Calculate total
        BigDecimal total = itemsList.stream()
                .map(item -> item.getQuantity().multiply(new BigDecimal("100")))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        SmpStockController.PurchaseRequestVO request = new SmpStockController.PurchaseRequestVO(
                requestNumberLabel.getText(),
                LocalDateTime.now(),
                urgencyCombo.getValue(),
                itemsList.size(),
                total,
                "EN ATTENTE COMPTA"
        );

        if (onSubmitCallback != null) {
            onSubmitCallback.accept(request);
        }

        AlertUtil.showInfo("Demande créée",
                "Demande d'achat " + requestNumberLabel.getText() + " créée !\n\n" +
                        "📤 Envoyée au service COMPTABILITÉ pour validation financière.");

        closeWindow();
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) requestNumberLabel.getScene().getWindow()).close();
    }

    // VO Class
    public static class RequestItemVO {
        private final String sku;
        private final String materialName;
        private final BigDecimal currentStock;
        private final BigDecimal minStock;
        private final BigDecimal quantity;
        private final String unit;

        public RequestItemVO(String sku, String materialName, BigDecimal currentStock,
                             BigDecimal minStock, BigDecimal quantity, String unit) {
            this.sku = sku;
            this.materialName = materialName;
            this.currentStock = currentStock;
            this.minStock = minStock;
            this.quantity = quantity;
            this.unit = unit;
        }

        public String getSku() { return sku; }
        public String getMaterialName() { return materialName; }
        public BigDecimal getCurrentStock() { return currentStock; }
        public BigDecimal getMinStock() { return minStock; }
        public BigDecimal getQuantity() { return quantity; }
        public String getUnit() { return unit; }
    }
}