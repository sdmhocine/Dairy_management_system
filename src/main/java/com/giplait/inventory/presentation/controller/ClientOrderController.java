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

public class ClientOrderController {

    @FXML private TableView<OrderVO> ordersTable;
    @FXML private TableColumn<OrderVO, String> colOrderNumber;
    @FXML private TableColumn<OrderVO, String> colDate;
    @FXML private TableColumn<OrderVO, String> colClient;
    @FXML private TableColumn<OrderVO, BigDecimal> colTotal;
    @FXML private TableColumn<OrderVO, String> colStatus;

    @FXML private Button newOrderButton;
    @FXML private Button validateButton;
    @FXML private Button shipButton;
    @FXML private Label infoLabel;

    private final ObservableList<OrderVO> ordersList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSelectionListener();
        checkPermissions();
        loadOrders();
    }

    private void setupTableColumns() {
        colOrderNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getOrderNumber()));
        colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colClient.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getClientName()));
        colTotal.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getTotal()));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colStatus.setCellFactory(tc -> new TableCell<OrderVO, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "BROUILLON" -> setStyle("-fx-text-fill: #95a5a6;");
                        case "CONFIRMEE" -> setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
                        case "EN_PREPARATION" -> setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
                        case "EXPEDIEE" -> setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        case "LIVREE" -> setStyle("-fx-text-fill: #2ecc71;");
                    }
                }
            }
        });

        ordersTable.setItems(ordersList);
    }

    private void setupSelectionListener() {
        ordersTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                validateButton.setDisable(!"BROUILLON".equals(sel.getStatus()));
                shipButton.setDisable(!"CONFIRMEE".equals(sel.getStatus()) && !"EN_PREPARATION".equals(sel.getStatus()));
            } else {
                validateButton.setDisable(true);
                shipButton.setDisable(true);
            }
        });
    }

    private void checkPermissions() {
        boolean canCreate = SessionManager.isCommercial() || SessionManager.isAdmin();
        boolean canValidate = SessionManager.isCommercial() || SessionManager.isSpf() || SessionManager.isAdmin();

        newOrderButton.setDisable(!canCreate);
        validateButton.setDisable(true);
        shipButton.setDisable(true);

        if (canCreate) {
            infoLabel.setText("📝 Créez et gérez les commandes clients");
            infoLabel.setStyle("-fx-text-fill: #27ae60;");
        } else {
            infoLabel.setText("👁️ Mode consultation - Commandes clients");
            infoLabel.setStyle("-fx-text-fill: #e67e22;");
        }
    }

    private void loadOrders() {
        ordersList.clear();

        ordersList.add(new OrderVO("CMD-20240417-001", LocalDateTime.now().minusHours(3),
                "Super U Saïda", new BigDecimal("125000"), "CONFIRMEE"));
        ordersList.add(new OrderVO("CMD-20240417-002", LocalDateTime.now().minusHours(1),
                "Carrefour Market", new BigDecimal("87500"), "EN_PREPARATION"));
        ordersList.add(new OrderVO("CMD-20240416-001", LocalDateTime.now().minusDays(1),
                "EPIC Lait", new BigDecimal("45000"), "EXPEDIEE"));
        ordersList.add(new OrderVO("CMD-20240416-002", LocalDateTime.now().minusDays(1),
                "Restaurant El Waha", new BigDecimal("12500"), "BROUILLON"));

        ordersTable.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleNewOrder() {
        AlertUtil.showInfo("Nouvelle Commande",
                "Création d'une nouvelle commande client.\n\n" +
                        "1. Sélectionnez le client\n" +
                        "2. Ajoutez les produits\n" +
                        "3. Vérifiez le stock disponible");
    }

    @FXML
    private void handleValidate() {
        OrderVO selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            AlertUtil.showInfo("Valider Commande",
                    "Validation de la commande: " + selected.getOrderNumber() + "\n\n" +
                            "Client: " + selected.getClientName() + "\n" +
                            "Montant: " + selected.getTotal() + " DA\n\n" +
                            "Vérification du stock PF...");
        }
    }

    @FXML
    private void handleShip() {
        OrderVO selected = ordersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            AlertUtil.showInfo("Expédition",
                    "Préparation de l'expédition: " + selected.getOrderNumber() + "\n\n" +
                            "Cette action génère un bon de livraison et met à jour le stock SPF.");
        }
    }

    @FXML
    private void handleRefresh() {
        loadOrders();
    }

    @FXML
    private void handleClose() {
        ((Stage) ordersTable.getScene().getWindow()).close();
    }

    // VO Class
    public static class OrderVO {
        private final String orderNumber;
        private final LocalDateTime orderDate;
        private final String clientName;
        private final BigDecimal total;
        private final String status;

        public OrderVO(String orderNumber, LocalDateTime orderDate, String clientName, BigDecimal total, String status) {
            this.orderNumber = orderNumber;
            this.orderDate = orderDate;
            this.clientName = clientName;
            this.total = total;
            this.status = status;
        }

        public String getOrderNumber() { return orderNumber; }
        public LocalDateTime getOrderDate() { return orderDate; }
        public String getFormattedDate() { return orderDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
        public String getClientName() { return clientName; }
        public BigDecimal getTotal() { return total; }
        public String getStatus() { return status; }
    }
}