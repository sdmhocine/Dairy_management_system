package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SupplyRequestController {

    @FXML private TableView<SupplyRequestVO> requestsTable;
    @FXML private TableColumn<SupplyRequestVO, String> colRequestNumber;
    @FXML private TableColumn<SupplyRequestVO, String> colDate;
    @FXML private TableColumn<SupplyRequestVO, String> colLine;
    @FXML private TableColumn<SupplyRequestVO, String> colStatus;

    @FXML private Button processButton;
    @FXML private Button newRequestButton;
    @FXML private Label infoLabel;

    private final ObservableList<SupplyRequestVO> requestsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSelectionListener();
        checkPermissions();
        loadRequests();
    }

    private void setupTableColumns() {
        colRequestNumber.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getRequestNumber()));
        colDate.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getFormattedDate()));
        colLine.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getProductionLine()));
        colStatus.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus()));

        requestsTable.setItems(requestsList);
    }

    private void setupSelectionListener() {
        requestsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selection) -> {
            processButton.setDisable(selection == null || !"EN_ATTENTE".equals(selection.getStatus()));
        });
    }

    private void checkPermissions() {
        // SMP can process requests, Production can create them
        boolean isSmp = SessionManager.isSmp() || SessionManager.isAdmin();
        boolean isProduction = SessionManager.isProduction() || SessionManager.isAdmin();

        processButton.setDisable(true);
        processButton.setVisible(isSmp);
        newRequestButton.setDisable(!isProduction);

        if (isSmp) {
            infoLabel.setText("📦 Service SMP - Traitez les demandes d'approvisionnement");
            infoLabel.setStyle("-fx-text-fill: #27ae60;");
        } else if (isProduction) {
            infoLabel.setText("🏭 Production - Créez des demandes d'approvisionnement");
            infoLabel.setStyle("-fx-text-fill: #3498db;");
        }
    }

    private void loadRequests() {
        requestsList.clear();

        // Sample data
        SupplyRequestVO req1 = new SupplyRequestVO();
        req1.setRequestNumber("DA-20240417-001");
        req1.setRequestDate(LocalDateTime.now().minusHours(2));
        req1.setProductionLine("Ligne Lait et Lben");
        req1.setStatus("EN_ATTENTE");

        SupplyRequestVO req2 = new SupplyRequestVO();
        req2.setRequestNumber("DA-20240417-002");
        req2.setRequestDate(LocalDateTime.now().minusDays(1));
        req2.setProductionLine("Ligne Yaourt");
        req2.setStatus("LIVRE");

        requestsList.addAll(req1, req2);

        if (!requestsList.isEmpty()) {
            requestsTable.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void handleProcess() {
        SupplyRequestVO selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            AlertUtil.showInfo("Traitement SMP",
                    "Traitement de la demande: " + selected.getRequestNumber() + "\n" +
                            "Ligne: " + selected.getProductionLine() + "\n\n" +
                            "Vérification du stock MP et préparation de la livraison.");
        }
    }

    @FXML
    private void handleNewRequest() {
        AlertUtil.showInfo("Nouvelle demande",
                "Création d'une demande d'approvisionnement\n\n" +
                        "Sélectionnez les matières premières nécessaires.");
    }

    @FXML
    private void handleRefresh() {
        loadRequests();
    }

    @FXML
    private void handleClose() {
        ((Stage) requestsTable.getScene().getWindow()).close();
    }

    // VO Class
    public static class SupplyRequestVO {
        private String requestNumber;
        private LocalDateTime requestDate;
        private String productionLine;
        private String status;

        public String getRequestNumber() { return requestNumber; }
        public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }

        public LocalDateTime getRequestDate() { return requestDate; }
        public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

        public String getFormattedDate() {
            return requestDate != null ?
                    requestDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";
        }

        public String getProductionLine() { return productionLine; }
        public void setProductionLine(String productionLine) { this.productionLine = productionLine; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
    }
}