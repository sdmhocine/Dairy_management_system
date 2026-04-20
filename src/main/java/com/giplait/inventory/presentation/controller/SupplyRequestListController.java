package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SupplyRequestListController {

    @FXML private TableView<SupplyRequestVO> requestsTable;
    @FXML private TableColumn<SupplyRequestVO, String> colRequestNumber;
    @FXML private TableColumn<SupplyRequestVO, String> colDate;
    @FXML private TableColumn<SupplyRequestVO, String> colLine;
    @FXML private TableColumn<SupplyRequestVO, Integer> colItems;
    @FXML private TableColumn<SupplyRequestVO, String> colStatus;
    @FXML private TableView<RequestDetailVO> detailsTable;
    @FXML private TableColumn<RequestDetailVO, String> colMaterial;
    @FXML private TableColumn<RequestDetailVO, BigDecimal> colRequested;
    @FXML private TableColumn<RequestDetailVO, BigDecimal> colDelivered;
    @FXML private TableColumn<RequestDetailVO, String> colStock;
    @FXML private Button validateButton;
    @FXML private Button rejectButton;
    @FXML private Button deliverButton;
    @FXML private Label infoLabel;

    private final ObservableList<SupplyRequestVO> requestsList = FXCollections.observableArrayList();
    private final ObservableList<RequestDetailVO> detailsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colRequestNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestNumber()));
        colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colLine.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProductionLine()));
        colItems.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getItemCount()));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        requestsTable.setItems(requestsList);

        colMaterial.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMaterialName()));
        colRequested.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getQuantityRequested()));
        colDelivered.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getQuantityDelivered()));
        colStock.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCurrentStock()));
        detailsTable.setItems(detailsList);

        requestsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                detailsList.clear();
                detailsList.add(new RequestDetailVO("Lait Cru", new BigDecimal("3000"), BigDecimal.ZERO, "15000 L"));
                detailsList.add(new RequestDetailVO("Bouteille 1L", new BigDecimal("3000"), BigDecimal.ZERO, "50000 PC"));
                boolean isPending = "EN_ATTENTE".equals(sel.getStatus());
                validateButton.setDisable(!isPending);
                rejectButton.setDisable(!isPending);
                deliverButton.setDisable(!"VALIDE".equals(sel.getStatus()));
            }
        });

        checkPermissions();
        loadRequests();
    }

    private void checkPermissions() {
        boolean isSmp = SessionManager.isSmp() || SessionManager.isAdmin();
        validateButton.setDisable(true);
        rejectButton.setDisable(true);
        deliverButton.setDisable(true);
        infoLabel.setText(isSmp ? "📦 Service SMP - Validez les demandes" : "👁️ Mode consultation");
    }

    private void loadRequests() {
        requestsList.clear();
        requestsList.add(new SupplyRequestVO("DA-240418-001", LocalDateTime.now().minusHours(2), "Ligne Lait et Lben", 3, "EN_ATTENTE"));
        requestsList.add(new SupplyRequestVO("DA-240418-002", LocalDateTime.now().minusHours(1), "Ligne Yaourt", 2, "EN_ATTENTE"));
    }

    @FXML private void handleValidate() {
        SupplyRequestVO sel = requestsTable.getSelectionModel().getSelectedItem();
        if (sel != null) { sel.setStatus("VALIDE"); requestsTable.refresh(); }
    }
    @FXML private void handleReject() {
        SupplyRequestVO sel = requestsTable.getSelectionModel().getSelectedItem();
        if (sel != null) { sel.setStatus("REFUSE"); requestsTable.refresh(); }
    }
    @FXML private void handleDeliver() {
        SupplyRequestVO sel = requestsTable.getSelectionModel().getSelectedItem();
        if (sel != null) { sel.setStatus("LIVRE"); requestsTable.refresh(); }
    }
    @FXML private void handleClose() { ((Stage) requestsTable.getScene().getWindow()).close(); }

    public static class SupplyRequestVO {
        private final String requestNumber, productionLine;
        private final LocalDateTime requestDate;
        private final int itemCount;
        private String status;
        public SupplyRequestVO(String rn, LocalDateTime rd, String pl, int ic, String s) {
            requestNumber = rn; requestDate = rd; productionLine = pl; itemCount = ic; status = s;
        }
        public String getRequestNumber() { return requestNumber; }
        public LocalDateTime getRequestDate() { return requestDate; }
        public String getFormattedDate() { return requestDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
        public String getProductionLine() { return productionLine; }
        public int getItemCount() { return itemCount; }
        public String getStatus() { return status; }
        public void setStatus(String s) { status = s; }
    }

    public static class RequestDetailVO {
        private final String materialName, currentStock;
        private final BigDecimal quantityRequested, quantityDelivered;
        public RequestDetailVO(String mn, BigDecimal qr, BigDecimal qd, String cs) {
            materialName = mn; quantityRequested = qr; quantityDelivered = qd; currentStock = cs;
        }
        public String getMaterialName() { return materialName; }
        public BigDecimal getQuantityRequested() { return quantityRequested; }
        public BigDecimal getQuantityDelivered() { return quantityDelivered; }
        public String getCurrentStock() { return currentStock; }
    }
}