package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Predicate;

public class AchatController {

    // --- Search & Filters ---
    @FXML private TextField globalSearchField;
    @FXML private ComboBox<String> filterUrgency;

    // --- Main Table ---
    @FXML private TableView<ComptabiliteController.PurchaseRequestVO> requestsTable;
    @FXML private TableColumn<ComptabiliteController.PurchaseRequestVO, String> colRequestNumber;
    @FXML private TableColumn<ComptabiliteController.PurchaseRequestVO, String> colDate;
    @FXML private TableColumn<ComptabiliteController.PurchaseRequestVO, String> colUrgency;
    @FXML private TableColumn<ComptabiliteController.PurchaseRequestVO, Integer> colItems;
    @FXML private TableColumn<ComptabiliteController.PurchaseRequestVO, BigDecimal> colTotal;
    @FXML private TableColumn<ComptabiliteController.PurchaseRequestVO, String> colStatus;
    @FXML private TableColumn<ComptabiliteController.PurchaseRequestVO, String> colRequestedBy;

    // --- Details Table ---
    @FXML private TableView<SupplyRequestFormController.RequestLineVO> detailsTable;
    @FXML private TableColumn<SupplyRequestFormController.RequestLineVO, String> colMaterial;
    @FXML private TableColumn<SupplyRequestFormController.RequestLineVO, BigDecimal> colQuantity;
    @FXML private TableColumn<SupplyRequestFormController.RequestLineVO, String> colUnit;
    @FXML private TableColumn<SupplyRequestFormController.RequestLineVO, BigDecimal> colEstimatedPrice;

    // --- Allocation Form ---
    @FXML private ComboBox<String> supplierCombo;
    @FXML private TextField negotiatedPriceField;
    @FXML private TextField deliveryDaysField;
    @FXML private TextArea notesArea;

    // --- Buttons & KPI ---
    @FXML private Button studyButton;
    @FXML private Button rejectButton;
    @FXML private Button createOrderButton;
    @FXML private Label pendingBadge;
    @FXML private Label pendingAchatLabel;
    @FXML private Label pendingComptaLabel;
    @FXML private Label validatedLabel;
    @FXML private Label userLabel;
    @FXML private Label errorLabel;

    // --- Data Lists ---
    private final ObservableList<ComptabiliteController.PurchaseRequestVO> masterData = FXCollections.observableArrayList();
    private FilteredList<ComptabiliteController.PurchaseRequestVO> filteredData;
    private final ObservableList<SupplyRequestFormController.RequestLineVO> detailsList = FXCollections.observableArrayList();

    private ComptabiliteController.PurchaseRequestVO selectedRequest;

    @FXML
    public void initialize() {
        // 1. Initialize Tables
        setupRequestsTable();
        setupDetailsTable();
        setupSupplierCombo();

        // 2. Setup Reactive Search/Filters
        setupFilteringLogic();

        // 3. Setup Listeners
        setupSelectionListener();

        // 4. Initial Load
        checkPermissions();
        loadRequests();
        updateKPIs();
    }

    /**
     * ERP-Level Search: Combines Search Bar + Urgency Dropdown
     */
    private void setupFilteringLogic() {
        filteredData = new FilteredList<>(masterData, p -> true);

        // Bind filter to search field and combo box
        Predicate<ComptabiliteController.PurchaseRequestVO> searchPredicate = req -> {
            String searchText = globalSearchField.getText() == null ? "" : globalSearchField.getText().toLowerCase();
            String urgencyFilter = filterUrgency.getValue();

            boolean matchesSearch = req.getRequestNumber().toLowerCase().contains(searchText) ||
                    req.getRequestedBy().toLowerCase().contains(searchText);

            boolean matchesUrgency = (urgencyFilter == null || urgencyFilter.equals("Toutes")) ||
                    req.getUrgency().equals(urgencyFilter);

            return matchesSearch && matchesUrgency;
        };

        globalSearchField.textProperty().addListener((obs, old, val) -> filteredData.setPredicate(searchPredicate));
        filterUrgency.valueProperty().addListener((obs, old, val) -> filteredData.setPredicate(searchPredicate));

        SortedList<ComptabiliteController.PurchaseRequestVO> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(requestsTable.comparatorProperty());
        requestsTable.setItems(sortedData);

        filterUrgency.getItems().addAll("Toutes", "TRES_URGENT", "URGENT", "NORMAL");
    }

    private void setupRequestsTable() {
        colRequestNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestNumber()));
        colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colUrgency.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUrgency()));
        colItems.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getItemCount()));
        colTotal.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getTotalAmount()));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        colRequestedBy.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestedBy()));

        // Styling for Urgency (Badges)
        colUrgency.setCellFactory(tc -> new TableCell<PurchaseRequestVO, String>() {
            @Override
            protected void updateItem(String urgency, boolean empty) {
                super.updateItem(urgency, empty);
                if (empty || urgency == null) {
                    setText(null); setStyle("");
                } else {
                    setText(urgency);
                    if (urgency.equals("TRES_URGENT")) setStyle("-fx-text-fill: #e53e3e; -fx-font-weight: bold;");
                    else if (urgency.equals("URGENT")) setStyle("-fx-text-fill: #dd6b20; -fx-font-weight: bold;");
                    else setStyle("-fx-text-fill: #38a169;");
                }
            }
        });
    }

    private void setupSelectionListener() {
        requestsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            this.selectedRequest = sel;
            if (sel != null) {
                loadRequestDetails(sel);
                manageWorkflowButtons(sel);
                // Pre-fill allocation if already started
                notesArea.setText("Analyse de la demande " + sel.getRequestNumber());
            } else {
                detailsList.clear();
                disableAllActions();
            }
        });
    }

    private void manageWorkflowButtons(ComptabiliteController.PurchaseRequestVO req) {
        String status = req.getStatus();
        boolean isAchat = SessionManager.isAchat() || SessionManager.isAdmin();

        // Business Rules
        studyButton.setDisable(!isAchat || !status.equals("EN_ATTENTE_ACHAT"));
        rejectButton.setDisable(!isAchat || !status.equals("EN_ATTENTE_ACHAT"));
        createOrderButton.setDisable(!isAchat || !status.equals("VALIDE_COMPTA"));
    }

    @FXML
    private void handleStudyAndSubmit() {
        if (selectedRequest == null) return;

        // 1. Validation
        if (supplierCombo.getValue() == null) {
            showError("Erreur: Fournisseur obligatoire pour l'allocation.");
            return;
        }

        // 2. Logic
        boolean confirm = AlertUtil.showConfirmation("Transmission Comptabilité",
                "Voulez-vous transmettre la DA " + selectedRequest.getRequestNumber() + " pour validation financière ?");

        if (confirm) {
            selectedRequest.setStatus("EN_ATTENTE_COMPTA");
            refreshView();
            AlertUtil.showInfo("Succès", "Demande transmise au flux Comptabilité.");
        }
    }

    private void refreshView() {
        requestsTable.refresh();
        updateKPIs();
        clearAllocationForm();
        errorLabel.setVisible(false);
    }

    private void updateKPIs() {
        long countAchat = masterData.stream().filter(r -> r.getStatus().equals("EN_ATTENTE_ACHAT")).count();
        long countCompta = masterData.stream().filter(r -> r.getStatus().equals("EN_ATTENTE_COMPTA")).count();
        long countOk = masterData.stream().filter(r -> r.getStatus().equals("VALIDE_COMPTA")).count();

        pendingAchatLabel.setText(String.valueOf(countAchat));
        pendingComptaLabel.setText(String.valueOf(countCompta));
        validatedLabel.setText(String.valueOf(countOk));
        pendingBadge.setText(countAchat + " À TRAITER");
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
    }

    private void clearAllocationForm() {
        supplierCombo.setValue(null);
        negotiatedPriceField.clear();
        deliveryDaysField.clear();
        notesArea.clear();
    }

    // --- The rest of your existing setupDetailsTable, checkPermissions, handleRefresh, etc. ---
    // (Ensure you use masterData.add instead of requestsList.add to work with FilteredList)
}