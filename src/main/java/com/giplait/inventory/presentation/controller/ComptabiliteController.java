package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ComptabiliteController {

    // ==================== TAB 1: VALIDATION ====================
    @FXML private TableView<PurchaseRequestVO> requestsTable;
    @FXML private TableColumn<PurchaseRequestVO, String> colRequestNumber;
    @FXML private TableColumn<PurchaseRequestVO, String> colRequestDate;
    @FXML private TableColumn<PurchaseRequestVO, String> colUrgency;
    @FXML private TableColumn<PurchaseRequestVO, String> colRequestedBy;
    @FXML private TableColumn<PurchaseRequestVO, Integer> colItems;
    @FXML private TableColumn<PurchaseRequestVO, BigDecimal> colTotalAmount;
    @FXML private TableColumn<PurchaseRequestVO, String> colStatus;

    @FXML private TableView<RequestItemVO> itemsTable;
    @FXML private TableColumn<RequestItemVO, String> colMaterial;
    @FXML private TableColumn<RequestItemVO, BigDecimal> colQuantity;
    @FXML private TableColumn<RequestItemVO, String> colUnit;
    @FXML private TableColumn<RequestItemVO, BigDecimal> colEstimatedPrice;
    @FXML private TableColumn<RequestItemVO, BigDecimal> colLineTotal;

    @FXML private Label totalHTLabel;
    @FXML private Label tvaLabel;
    @FXML private Label totalTTCLabel;
    @FXML private Label remainingBudgetLabel;
    @FXML private Label budgetLabel;
    @FXML private TextArea validationNotes;
    @FXML private Button validateButton;
    @FXML private Button rejectButton;
    @FXML private Label errorLabel;
    @FXML private Label pendingLabel;
    @FXML private Label validatedLabel;
    @FXML private Label rejectedLabel;

    // ==================== TAB 2: HISTORIQUE ====================
    @FXML private TableView<HistoryVO> historyTable;
    @FXML private TableColumn<HistoryVO, String> colHistoryDate;
    @FXML private TableColumn<HistoryVO, String> colHistoryRequest;
    @FXML private TableColumn<HistoryVO, String> colHistoryUrgency;
    @FXML private TableColumn<HistoryVO, String> colHistoryRequestedBy;
    @FXML private TableColumn<HistoryVO, Integer> colHistoryItems;
    @FXML private TableColumn<HistoryVO, BigDecimal> colHistoryAmount;
    @FXML private TableColumn<HistoryVO, String> colHistoryStatus;
    @FXML private TableColumn<HistoryVO, String> colHistoryValidatedBy;
    @FXML private TableColumn<HistoryVO, String> colHistoryNotes;

    @FXML private ComboBox<String> historyStatusFilter;
    @FXML private DatePicker historyStartDate;
    @FXML private DatePicker historyEndDate;
    @FXML private TextField historySearchField;
    @FXML private Label historyTotalLabel;
    @FXML private Label historyValidatedLabel;
    @FXML private Label historyRejectedLabel;
    @FXML private Label historyTotalAmountLabel;

    // ==================== TAB 3: FACTURES ====================
    @FXML private TableView<InvoiceVO> invoicesTable;
    @FXML private TableColumn<InvoiceVO, String> colInvoiceNumber;
    @FXML private TableColumn<InvoiceVO, String> colInvoiceDate;
    @FXML private TableColumn<InvoiceVO, String> colInvoiceSupplier;
    @FXML private TableColumn<InvoiceVO, BigDecimal> colInvoiceAmount;
    @FXML private TableColumn<InvoiceVO, String> colInvoiceStatus;
    @FXML private TableColumn<InvoiceVO, String> colInvoiceDueDate;
    @FXML private TextField invoiceSearchField;
    @FXML private Button newInvoiceButton;
    @FXML private Label invoicesTotalLabel;
    @FXML private Label invoicesPendingLabel;
    @FXML private Label invoicesPaidLabel;

    @FXML private Label userLabel;
    @FXML private Label statusLabel;

    private final ObservableList<PurchaseRequestVO> requestsList = FXCollections.observableArrayList();
    private final ObservableList<RequestItemVO> itemsList = FXCollections.observableArrayList();
    private final ObservableList<HistoryVO> historyList = FXCollections.observableArrayList();
    private final ObservableList<HistoryVO> allHistoryList = FXCollections.observableArrayList();
    private final ObservableList<InvoiceVO> invoicesList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupRequestsTable();
        setupItemsTable();
        setupHistoryTable();
        setupHistoryFilters();
        setupInvoicesTable();
        setupSelectionListener();
        loadAllData();
        showUserInfo();
    }

    private void setupRequestsTable() {
        colRequestNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestNumber()));
        colRequestDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colUrgency.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUrgency()));
        colRequestedBy.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestedBy()));
        colItems.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getItemCount()));
        colTotalAmount.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getTotalAmount()));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colUrgency.setCellFactory(tc -> new TableCell<PurchaseRequestVO, String>() {
            @Override
            protected void updateItem(String urgency, boolean empty) {
                super.updateItem(urgency, empty);
                if (empty || urgency == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(urgency);
                    switch (urgency) {
                        case "TRÈS URGENT" -> setStyle("-fx-background-color: #fdedec; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        case "URGENT" -> setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                        default -> setStyle("-fx-text-fill: #27ae60;");
                    }
                }
            }
        });

        requestsTable.setItems(requestsList);
    }

    private void setupItemsTable() {
        colMaterial.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMaterialName()));
        colQuantity.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getQuantity()));
        colUnit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUnit()));
        colEstimatedPrice.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getEstimatedPrice()));
        colLineTotal.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getLineTotal()));
        itemsTable.setItems(itemsList);
    }

    private void setupHistoryTable() {
        colHistoryDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colHistoryRequest.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestNumber()));
        colHistoryUrgency.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUrgency()));
        colHistoryRequestedBy.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestedBy()));
        colHistoryItems.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getItemCount()));
        colHistoryAmount.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getAmount()));
        colHistoryStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        colHistoryValidatedBy.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getValidatedBy()));
        colHistoryNotes.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNotes()));

        colHistoryStatus.setCellFactory(tc -> new TableCell<HistoryVO, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    if ("VALIDÉ".equals(status)) {
                        setStyle("-fx-background-color: #d5f5e3; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else if ("REFUSÉ".equals(status)) {
                        setStyle("-fx-background-color: #fdedec; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });

        historyTable.setItems(historyList);
    }

    private void setupHistoryFilters() {
        historyStatusFilter.getItems().addAll("Tous", "VALIDÉ", "REFUSÉ");
        historyStatusFilter.setValue("Tous");
        historyStartDate.setValue(LocalDate.now().minusDays(30));
        historyEndDate.setValue(LocalDate.now());

        historyStatusFilter.setOnAction(e -> filterHistory());
        historyStartDate.setOnAction(e -> filterHistory());
        historyEndDate.setOnAction(e -> filterHistory());
        historySearchField.textProperty().addListener((obs, old, val) -> filterHistory());
    }

    private void filterHistory() {
        String status = historyStatusFilter.getValue();
        LocalDate start = historyStartDate.getValue();
        LocalDate end = historyEndDate.getValue();
        String search = historySearchField.getText().toLowerCase();

        ObservableList<HistoryVO> filtered = FXCollections.observableArrayList();
        for (HistoryVO h : allHistoryList) {
            boolean matchesStatus = "Tous".equals(status) || h.getStatus().equals(status);
            boolean matchesDate = true;
            if (start != null && end != null && h.getValidationDate() != null) {
                LocalDate valDate = h.getValidationDate().toLocalDate();
                matchesDate = !valDate.isBefore(start) && !valDate.isAfter(end);
            }
            boolean matchesSearch = search.isEmpty() ||
                    h.getRequestNumber().toLowerCase().contains(search) ||
                    (h.getNotes() != null && h.getNotes().toLowerCase().contains(search));

            if (matchesStatus && matchesDate && matchesSearch) {
                filtered.add(h);
            }
        }
        historyTable.setItems(filtered);
        updateHistoryStats(filtered);
    }

    private void updateHistoryStats(ObservableList<HistoryVO> list) {
        long validated = list.stream().filter(h -> "VALIDÉ".equals(h.getStatus())).count();
        long rejected = list.stream().filter(h -> "REFUSÉ".equals(h.getStatus())).count();
        BigDecimal totalValidated = list.stream()
                .filter(h -> "VALIDÉ".equals(h.getStatus()))
                .map(HistoryVO::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        historyTotalLabel.setText("Total: " + list.size());
        historyValidatedLabel.setText("✅ Validées: " + validated);
        historyRejectedLabel.setText("❌ Refusées: " + rejected);
        historyTotalAmountLabel.setText(String.format("💰 Total validé: %,.0f DA", totalValidated));
    }

    private void setupInvoicesTable() {
        colInvoiceNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getInvoiceNumber()));
        colInvoiceDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colInvoiceSupplier.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSupplier()));
        colInvoiceAmount.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getAmount()));
        colInvoiceStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        colInvoiceDueDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDueDate()));

        colInvoiceStatus.setCellFactory(tc -> new TableCell<InvoiceVO, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "PAYÉE" -> setStyle("-fx-background-color: #d5f5e3; -fx-text-fill: #27ae60;");
                        case "EN ATTENTE" -> setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                        case "RETARD" -> setStyle("-fx-background-color: #fdedec; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        default -> setStyle("");
                    }
                }
            }
        });

        invoicesTable.setItems(invoicesList);
        invoiceSearchField.textProperty().addListener((obs, old, val) -> filterInvoices());
    }

    private void filterInvoices() {
        String search = invoiceSearchField.getText().toLowerCase();
        if (search.isEmpty()) {
            invoicesTable.setItems(invoicesList);
            return;
        }
        ObservableList<InvoiceVO> filtered = FXCollections.observableArrayList();
        for (InvoiceVO inv : invoicesList) {
            if (inv.getInvoiceNumber().toLowerCase().contains(search) ||
                    inv.getSupplier().toLowerCase().contains(search)) {
                filtered.add(inv);
            }
        }
        invoicesTable.setItems(filtered);
    }

    private void setupSelectionListener() {
        requestsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                loadRequestItems(sel);
                boolean canValidate = "EN ATTENTE COMPTA".equals(sel.getStatus());
                validateButton.setDisable(!canValidate);
                rejectButton.setDisable(!canValidate);
            } else {
                itemsList.clear();
                validateButton.setDisable(true);
                rejectButton.setDisable(true);
            }
        });
    }

    private void loadAllData() {
        loadRequests();
        loadHistory();
        loadInvoices();
        updateStats();
    }

    private void loadRequests() {
        requestsList.clear();
        requestsList.add(new PurchaseRequestVO("DA-240418-001", LocalDateTime.now().minusHours(2), "URGENT",
                "SMP Manager", 2, new BigDecimal("45000"), "EN ATTENTE COMPTA"));
        requestsList.add(new PurchaseRequestVO("DA-240418-002", LocalDateTime.now().minusHours(1), "NORMAL",
                "SMP Manager", 3, new BigDecimal("125000"), "EN ATTENTE COMPTA"));
    }

    private void loadRequestItems(PurchaseRequestVO request) {
        itemsList.clear();
        if ("DA-240418-001".equals(request.getRequestNumber())) {
            itemsList.add(new RequestItemVO("Poudre de Lait 25kg", new BigDecimal("100"), "KG", new BigDecimal("450.00")));
        } else {
            itemsList.add(new RequestItemVO("Bouteille 1L", new BigDecimal("10000"), "PC", new BigDecimal("12.50")));
        }

        BigDecimal totalHT = itemsList.stream().map(RequestItemVO::getLineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tva = totalHT.multiply(new BigDecimal("0.19"));
        BigDecimal totalTTC = totalHT.add(tva);

        totalHTLabel.setText(String.format("%,.2f DA", totalHT));
        tvaLabel.setText(String.format("%,.2f DA", tva));
        totalTTCLabel.setText(String.format("%,.2f DA", totalTTC));
    }

    private void loadHistory() {
        allHistoryList.clear();
        allHistoryList.add(new HistoryVO(LocalDateTime.now().minusDays(1), "DA-240417-001", "URGENT", "SMP Manager",
                2, new BigDecimal("85000"), "VALIDÉ", "Comptable", "Validé - Budget disponible"));
        allHistoryList.add(new HistoryVO(LocalDateTime.now().minusDays(2), "DA-240416-001", "NORMAL", "SMP Manager",
                3, new BigDecimal("125000"), "VALIDÉ", "Comptable", "Validé"));
        allHistoryList.add(new HistoryVO(LocalDateTime.now().minusDays(3), "DA-240415-001", "TRÈS URGENT", "Production",
                1, new BigDecimal("45000"), "REFUSÉ", "Comptable", "Budget insuffisant"));
        filterHistory();
    }

    private void loadInvoices() {
        invoicesList.clear();
        invoicesList.add(new InvoiceVO("FAC-240410-001", LocalDate.now().minusDays(8), "General Emballage",
                new BigDecimal("62500"), "PAYÉE", LocalDate.now().minusDays(1)));
        invoicesList.add(new InvoiceVO("FAC-240412-001", LocalDate.now().minusDays(6), "Farmel",
                new BigDecimal("450000"), "EN ATTENTE", LocalDate.now().plusDays(24)));
        invoicesList.add(new InvoiceVO("FAC-240401-001", LocalDate.now().minusDays(17), "Coopérative El Waha",
                new BigDecimal("250000"), "RETARD", LocalDate.now().minusDays(2)));
    }

    private void updateStats() {
        pendingLabel.setText(String.valueOf(requestsList.size()));
        validatedLabel.setText(String.valueOf(allHistoryList.stream().filter(h -> "VALIDÉ".equals(h.getStatus())).count()));
        rejectedLabel.setText(String.valueOf(allHistoryList.stream().filter(h -> "REFUSÉ".equals(h.getStatus())).count()));

        long pendingInvoices = invoicesList.stream().filter(i -> "EN ATTENTE".equals(i.getStatus()) || "RETARD".equals(i.getStatus())).count();
        BigDecimal pendingAmount = invoicesList.stream()
                .filter(i -> "EN ATTENTE".equals(i.getStatus()) || "RETARD".equals(i.getStatus()))
                .map(InvoiceVO::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paidAmount = invoicesList.stream()
                .filter(i -> "PAYÉE".equals(i.getStatus()))
                .map(InvoiceVO::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        invoicesTotalLabel.setText("Total factures: " + invoicesList.size());
        invoicesPendingLabel.setText(String.format("En attente: %,.0f DA", pendingAmount));
        invoicesPaidLabel.setText(String.format("Payées: %,.0f DA", paidAmount));
    }

    private void showUserInfo() {
        userLabel.setText("👤 " + SessionManager.getCurrentUserFullName() + " (Comptabilité)");
        statusLabel.setText("✅ Prêt");
    }

    @FXML
    private void handleValidate() {
        PurchaseRequestVO selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        AlertUtil.showInfo("Validation",
                "Demande " + selected.getRequestNumber() + " validée !\n\n" +
                        "✅ Validation financière effectuée\n" +
                        "📤 Transmise au service Achat");

        requestsList.remove(selected);
        allHistoryList.add(0, new HistoryVO(LocalDateTime.now(), selected.getRequestNumber(),
                selected.getUrgency(), selected.getRequestedBy(), selected.getItemCount(),
                selected.getTotalAmount(), "VALIDÉ", SessionManager.getCurrentUserFullName(),
                validationNotes.getText()));

        updateStats();
        filterHistory();
        validationNotes.clear();
    }

    @FXML
    private void handleReject() {
        PurchaseRequestVO selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        String reason = validationNotes.getText();
        if (reason == null || reason.trim().isEmpty()) {
            errorLabel.setText("Veuillez indiquer le motif du refus");
            errorLabel.setVisible(true);
            return;
        }

        AlertUtil.showInfo("Refus", "Demande " + selected.getRequestNumber() + " refusée.\nMotif: " + reason);

        requestsList.remove(selected);
        allHistoryList.add(0, new HistoryVO(LocalDateTime.now(), selected.getRequestNumber(),
                selected.getUrgency(), selected.getRequestedBy(), selected.getItemCount(),
                selected.getTotalAmount(), "REFUSÉ", SessionManager.getCurrentUserFullName(), reason));

        updateStats();
        filterHistory();
        validationNotes.clear();
        errorLabel.setVisible(false);
    }

    @FXML
    private void handleClearHistoryFilters() {
        historyStatusFilter.setValue("Tous");
        historyStartDate.setValue(LocalDate.now().minusDays(30));
        historyEndDate.setValue(LocalDate.now());
        historySearchField.clear();
    }

    @FXML
    private void handleRefreshHistory() {
        filterHistory();
    }

    @FXML
    private void handleNewInvoice() {
        AlertUtil.showInfo("Nouvelle Facture", "Création d'une nouvelle facture fournisseur...");
    }

    @FXML
    private void handleClose() {
        ((Stage) requestsTable.getScene().getWindow()).close();
    }

    // ==================== VO CLASSES ====================

    public static class PurchaseRequestVO {
        private final String requestNumber, urgency, requestedBy, status;
        private final LocalDateTime requestDate;
        private final int itemCount;
        private final BigDecimal totalAmount;
        public PurchaseRequestVO(String requestNumber, LocalDateTime requestDate, String urgency,
                                 String requestedBy, int itemCount, BigDecimal totalAmount, String status) {
            this.requestNumber = requestNumber; this.requestDate = requestDate; this.urgency = urgency;
            this.requestedBy = requestedBy; this.itemCount = itemCount; this.totalAmount = totalAmount;
            this.status = status;
        }
        public String getRequestNumber() { return requestNumber; }
        public LocalDateTime getRequestDate() { return requestDate; }
        public String getFormattedDate() { return requestDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
        public String getUrgency() { return urgency; }
        public String getRequestedBy() { return requestedBy; }
        public int getItemCount() { return itemCount; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public String getStatus() { return status; }
    }

    public static class RequestItemVO {
        private final String materialName, unit;
        private final BigDecimal quantity, estimatedPrice;
        public RequestItemVO(String materialName, BigDecimal quantity, String unit, BigDecimal estimatedPrice) {
            this.materialName = materialName; this.quantity = quantity; this.unit = unit; this.estimatedPrice = estimatedPrice;
        }
        public String getMaterialName() { return materialName; }
        public BigDecimal getQuantity() { return quantity; }
        public String getUnit() { return unit; }
        public BigDecimal getEstimatedPrice() { return estimatedPrice; }
        public BigDecimal getLineTotal() { return quantity.multiply(estimatedPrice); }
    }

    public static class HistoryVO {
        private final LocalDateTime validationDate;
        private final String requestNumber, urgency, requestedBy, status, validatedBy, notes;
        private final int itemCount;
        private final BigDecimal amount;
        public HistoryVO(LocalDateTime validationDate, String requestNumber, String urgency, String requestedBy,
                         int itemCount, BigDecimal amount, String status, String validatedBy, String notes) {
            this.validationDate = validationDate; this.requestNumber = requestNumber; this.urgency = urgency;
            this.requestedBy = requestedBy; this.itemCount = itemCount; this.amount = amount;
            this.status = status; this.validatedBy = validatedBy; this.notes = notes;
        }
        public LocalDateTime getValidationDate() { return validationDate; }
        public String getFormattedDate() { return validationDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")); }
        public String getRequestNumber() { return requestNumber; }
        public String getUrgency() { return urgency; }
        public String getRequestedBy() { return requestedBy; }
        public int getItemCount() { return itemCount; }
        public BigDecimal getAmount() { return amount; }
        public String getStatus() { return status; }
        public String getValidatedBy() { return validatedBy; }
        public String getNotes() { return notes; }
    }

    public static class InvoiceVO {
        private final String invoiceNumber, supplier, status;
        private final LocalDate invoiceDate, dueDate;
        private final BigDecimal amount;
        public InvoiceVO(String invoiceNumber, LocalDate invoiceDate, String supplier, BigDecimal amount, String status, LocalDate dueDate) {
            this.invoiceNumber = invoiceNumber; this.invoiceDate = invoiceDate; this.supplier = supplier;
            this.amount = amount; this.status = status; this.dueDate = dueDate;
        }
        public String getInvoiceNumber() { return invoiceNumber; }
        public LocalDate getInvoiceDate() { return invoiceDate; }
        public String getFormattedDate() { return invoiceDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
        public String getSupplier() { return supplier; }
        public BigDecimal getAmount() { return amount; }
        public String getStatus() { return status; }
        public LocalDate getDueDate() { return dueDate; }
        public String getFormattedDueDate() { return dueDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); }
    }
}