package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SmpStockController {

    // ==================== TAB 1: STOCK ACTUEL ====================
    @FXML
    private TableView<StockItemVO> stockTable;
    @FXML
    private TableColumn<StockItemVO, String> colSku;
    @FXML
    private TableColumn<StockItemVO, String> colName;
    @FXML
    private TableColumn<StockItemVO, String> colCategory;
    @FXML
    private TableColumn<StockItemVO, BigDecimal> colCurrentStock;
    @FXML
    private TableColumn<StockItemVO, String> colUnit;
    @FXML
    private TableColumn<StockItemVO, BigDecimal> colMinStock;
    @FXML
    private TableColumn<StockItemVO, String> colLocation;
    @FXML
    private TableColumn<StockItemVO, String> colSupplier;
    @FXML
    private TableColumn<StockItemVO, String> colLastUpdate;
    @FXML
    private TextField stockSearchField;

    // ==================== TAB 2: DEMANDES PRODUCTION ====================
    @FXML
    private TableView<SupplyRequestVO> requestsTable;
    @FXML
    private TableColumn<SupplyRequestVO, String> colReqNumber;
    @FXML
    private TableColumn<SupplyRequestVO, String> colReqDate;
    @FXML
    private TableColumn<SupplyRequestVO, String> colReqLine;
    @FXML
    private TableColumn<SupplyRequestVO, Integer> colReqItems;
    @FXML
    private TableColumn<SupplyRequestVO, String> colReqStatus;
    @FXML
    private TableView<RequestItemVO> requestItemsTable;
    @FXML
    private TableColumn<RequestItemVO, String> colItemMaterial;
    @FXML
    private TableColumn<RequestItemVO, BigDecimal> colItemRequested;
    @FXML
    private TableColumn<RequestItemVO, BigDecimal> colItemAvailable;
    @FXML
    private TableColumn<RequestItemVO, String> colItemStatus;
    @FXML
    private Button validateRequestBtn;
    @FXML
    private Button rejectRequestBtn;
    @FXML
    private Label pendingRequestsLabel;
    @FXML
    private Label validationMessage;

    // ==================== TAB 3: RÉCEPTIONS À VALIDER ====================
    @FXML
    private TableView<ReceptionVO> receptionsTable;
    @FXML
    private TableColumn<ReceptionVO, String> colRecNumber;
    @FXML
    private TableColumn<ReceptionVO, String> colRecDate;
    @FXML
    private TableColumn<ReceptionVO, String> colRecType;
    @FXML
    private TableColumn<ReceptionVO, String> colRecSupplier;
    @FXML
    private TableColumn<ReceptionVO, String> colRecStatus;
    @FXML
    private TableView<ReceptionItemVO> receptionItemsTable;
    @FXML
    private TableColumn<ReceptionItemVO, String> colRecMaterial;
    @FXML
    private TableColumn<ReceptionItemVO, BigDecimal> colRecQuantity;
    @FXML
    private TableColumn<ReceptionItemVO, String> colRecUnit;
    @FXML
    private TableColumn<ReceptionItemVO, String> colRecBatch;
    @FXML
    private TableColumn<ReceptionItemVO, String> colRecQuality;
    @FXML
    private Button validateReceptionBtn;
    @FXML
    private Button rejectReceptionBtn;
    @FXML
    private Label pendingReceptionsLabel;
    @FXML
    private Label receptionMessage;

    // ==================== TAB 4: DEMANDES D'ACHAT ====================
    @FXML
    private TableView<PurchaseRequestVO> purchaseRequestsTable;
    @FXML
    private TableColumn<PurchaseRequestVO, String> colPrNumber;
    @FXML
    private TableColumn<PurchaseRequestVO, String> colPrDate;
    @FXML
    private TableColumn<PurchaseRequestVO, String> colPrUrgency;
    @FXML
    private TableColumn<PurchaseRequestVO, Integer> colPrItems;
    @FXML
    private TableColumn<PurchaseRequestVO, BigDecimal> colPrTotal;
    @FXML
    private TableColumn<PurchaseRequestVO, String> colPrStatus;
    @FXML
    private TableColumn<PurchaseRequestVO, Void> colPrActions;
    @FXML
    private Button newPurchaseRequestBtn;
    @FXML
    private Label purchaseStatsLabel;
    @FXML
    private ComboBox<String> prStatusFilter;
    @FXML
    private ComboBox<String> prUrgencyFilter;
    @FXML
    private TextField prSearchField;

    // ==================== TAB 5: HISTORIQUE MOUVEMENTS ====================
    @FXML
    private TableView<StockMovementVO> historyTable;
    @FXML
    private TableColumn<StockMovementVO, String> colHistoryDate;
    @FXML
    private TableColumn<StockMovementVO, String> colHistoryType;
    @FXML
    private TableColumn<StockMovementVO, String> colHistoryReference;
    @FXML
    private TableColumn<StockMovementVO, String> colHistoryProduct;
    @FXML
    private TableColumn<StockMovementVO, BigDecimal> colHistoryQuantity;
    @FXML
    private TableColumn<StockMovementVO, String> colHistoryUnit;
    @FXML
    private TableColumn<StockMovementVO, BigDecimal> colHistoryBefore;
    @FXML
    private TableColumn<StockMovementVO, BigDecimal> colHistoryAfter;
    @FXML
    private TableColumn<StockMovementVO, String> colHistoryUser;
    @FXML
    private TableColumn<StockMovementVO, String> colHistoryNotes;
    @FXML
    private ComboBox<String> historyTypeFilter;
    @FXML
    private DatePicker historyStartDate;
    @FXML
    private DatePicker historyEndDate;
    @FXML
    private TextField historySearchField;
    @FXML
    private Label historyTotalLabel;
    @FXML
    private Label historyEntriesLabel;
    @FXML
    private Label historyExitsLabel;
    @FXML
    private Label historyAdjustmentsLabel;

    @FXML
    private Label userLabel;

    // Data lists
    private final ObservableList<StockItemVO> stockList = FXCollections.observableArrayList();
    private final ObservableList<SupplyRequestVO> requestsList = FXCollections.observableArrayList();
    private final ObservableList<RequestItemVO> requestItemsList = FXCollections.observableArrayList();
    private final ObservableList<ReceptionVO> receptionsList = FXCollections.observableArrayList();
    private final ObservableList<ReceptionItemVO> receptionItemsList = FXCollections.observableArrayList();
    private final ObservableList<PurchaseRequestVO> purchaseRequestsList = FXCollections.observableArrayList();
    private final ObservableList<StockMovementVO> historyList = FXCollections.observableArrayList();
    private final ObservableList<StockMovementVO> allHistoryList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupStockTable();
        setupRequestsTable();
        setupRequestItemsTable();
        setupReceptionsTable();
        setupReceptionItemsTable();
        setupPurchaseRequestsTable();
        setupPurchaseRequestsFilters();
        setupHistoryTable();
        setupHistoryFilters();
        setupSelectionListeners();
        loadAllData();
        showUserInfo();
    }

    // ==================== SETUP TABLES ====================

    private void setupStockTable() {
        colSku.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSku()));
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        colCategory.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));
        colCurrentStock.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getCurrentStock()));
        colUnit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUnit()));
        colMinStock.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getMinStock()));
        colLocation.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLocation()));
        colSupplier.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSupplier()));
        colLastUpdate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLastUpdate()));

        colCurrentStock.setCellFactory(tc -> new TableCell<StockItemVO, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal stock, boolean empty) {
                super.updateItem(stock, empty);
                if (empty || stock == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(stock.toString());
                    StockItemVO item = getTableView().getItems().get(getIndex());
                    if (stock.compareTo(BigDecimal.ZERO) == 0) {
                        setStyle("-fx-background-color: #fdedec; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    } else if (stock.compareTo(item.getMinStock()) <= 0) {
                        setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    }
                }
            }
        });

        stockTable.setItems(stockList);

        stockSearchField.textProperty().addListener((obs, old, val) -> filterStock());
    }

    private void filterStock() {
        String search = stockSearchField.getText().toLowerCase();
        if (search.isEmpty()) {
            stockTable.setItems(stockList);
            return;
        }
        ObservableList<StockItemVO> filtered = FXCollections.observableArrayList();
        for (StockItemVO item : stockList) {
            if (item.getSku().toLowerCase().contains(search) ||
                    item.getName().toLowerCase().contains(search) ||
                    item.getSupplier().toLowerCase().contains(search)) {
                filtered.add(item);
            }
        }
        stockTable.setItems(filtered);
    }

    private void setupRequestsTable() {
        colReqNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestNumber()));
        colReqDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colReqLine.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProductionLine()));
        colReqItems.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getItemCount()));
        colReqStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colReqStatus.setCellFactory(tc -> new TableCell<SupplyRequestVO, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    if ("EN_ATTENTE".equals(status)) {
                        setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                    } else if ("VALIDE".equals(status)) {
                        setStyle("-fx-background-color: #d5f5e3; -fx-text-fill: #27ae60;");
                    }
                }
            }
        });

        requestsTable.setItems(requestsList);
    }

    private void setupRequestItemsTable() {
        colItemMaterial.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMaterialName()));
        colItemRequested.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getQuantityRequested()));
        colItemAvailable.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getQuantityAvailable()));
        colItemStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAvailabilityStatus()));

        colItemStatus.setCellFactory(tc -> new TableCell<RequestItemVO, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    if ("✅ Disponible".equals(status)) {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else if ("⚠️ Stock insuffisant".equals(status)) {
                        setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
                    } else if ("❌ Rupture".equals(status)) {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });

        requestItemsTable.setItems(requestItemsList);
    }

    private void setupReceptionsTable() {
        colRecNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReceptionNumber()));
        colRecDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colRecType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));
        colRecSupplier.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSupplier()));
        colRecStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colRecStatus.setCellFactory(tc -> new TableCell<ReceptionVO, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    if ("EN_ATTENTE_SMP".equals(status)) {
                        setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                    } else if ("Lait validé par Labo".equals(status)) {
                        setStyle("-fx-background-color: #d5f5e3; -fx-text-fill: #27ae60;");
                    }
                }
            }
        });

        receptionsTable.setItems(receptionsList);
    }

    private void setupReceptionItemsTable() {
        colRecMaterial.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getMaterialName()));
        colRecQuantity.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getQuantity()));
        colRecUnit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUnit()));
        colRecBatch.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBatchNumber()));
        colRecQuality.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getQualityStatus()));

        receptionItemsTable.setItems(receptionItemsList);
    }

    private void setupPurchaseRequestsTable() {
        colPrNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getRequestNumber()));
        colPrDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colPrUrgency.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUrgency()));
        colPrItems.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getItemCount()));
        colPrTotal.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getTotalAmount()));
        colPrStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        colPrUrgency.setCellFactory(tc -> new TableCell<PurchaseRequestVO, String>() {
            @Override
            protected void updateItem(String urgency, boolean empty) {
                super.updateItem(urgency, empty);
                if (empty || urgency == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(urgency);
                    switch (urgency) {
                        case "TRÈS URGENT" ->
                                setStyle("-fx-background-color: #fdedec; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        case "URGENT" ->
                                setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                        default -> setStyle("-fx-text-fill: #27ae60;");
                    }
                }
            }
        });
        colPrStatus.setCellFactory(tc -> new TableCell<PurchaseRequestVO, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    switch (status) {
                        case "EN ATTENTE COMPTA" ->
                                setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                        case "VALIDÉ COMPTA" ->
                                setStyle("-fx-background-color: #d5f5e3; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        case "REFUSÉ COMPTA" ->
                                setStyle("-fx-background-color: #fdedec; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                        case "COMMANDE CRÉÉE" -> setStyle("-fx-background-color: #ebf5fb; -fx-text-fill: #2980b9;");
                        default -> setStyle("");
                    }
                }
            }
        });

        colPrActions.setCellFactory(tc -> new TableCell<PurchaseRequestVO, Void>() {
            private final Button viewBtn = new Button("👁️");

            {
                viewBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-cursor: hand;");
                viewBtn.setOnAction(e -> {
                    PurchaseRequestVO pr = getTableView().getItems().get(getIndex());
                    String statusInfo = switch (pr.getStatus()) {
                        case "EN ATTENTE COMPTA" -> "En attente de validation par Comptabilité";
                        case "VALIDÉ COMPTA" -> "Validé par Comptabilité - En attente Achat";
                        case "REFUSÉ COMPTA" -> "Refusé par Comptabilité";
                        case "COMMANDE CRÉÉE" -> "Commande fournisseur créée";
                        default -> pr.getStatus();
                    };
                    AlertUtil.showInfo("Détail demande",
                            "Demande: " + pr.getRequestNumber() + "\n" +
                                    "Urgence: " + pr.getUrgency() + "\n" +
                                    "Articles: " + pr.getItemCount() + "\n" +
                                    "Total: " + pr.getTotalAmount() + " DA\n" +
                                    "Statut: " + statusInfo);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : viewBtn);
            }
        });

        purchaseRequestsTable.setItems(purchaseRequestsList);
    }


    private void setupPurchaseRequestsFilters() {
        prStatusFilter.getItems().addAll("Tous", "EN ATTENTE COMPTA", "VALIDÉ COMPTA", "REFUSÉ COMPTA", "COMMANDE CRÉÉE");
        prStatusFilter.setValue("Tous");
        prUrgencyFilter.getItems().addAll("Tous", "NORMAL", "URGENT", "TRÈS URGENT");
        prUrgencyFilter.setValue("Tous");

        prStatusFilter.setOnAction(e -> filterPurchaseRequests());
        prUrgencyFilter.setOnAction(e -> filterPurchaseRequests());
        prSearchField.textProperty().addListener((obs, old, val) -> filterPurchaseRequests());
    }

    private void filterPurchaseRequests() {
        String status = prStatusFilter.getValue();
        String urgency = prUrgencyFilter.getValue();
        String search = prSearchField.getText().toLowerCase();

        ObservableList<PurchaseRequestVO> filtered = FXCollections.observableArrayList();
        for (PurchaseRequestVO pr : purchaseRequestsList) {
            boolean matchesStatus = "Tous".equals(status) || pr.getStatus().equals(status);
            boolean matchesUrgency = "Tous".equals(urgency) || pr.getUrgency().equals(urgency);
            boolean matchesSearch = search.isEmpty() || pr.getRequestNumber().toLowerCase().contains(search);
            if (matchesStatus && matchesUrgency && matchesSearch) {
                filtered.add(pr);
            }
        }
        purchaseRequestsTable.setItems(filtered);
        purchaseStatsLabel.setText(filtered.size() + " demande(s) - " +
                filtered.stream().filter(p -> "EN ATTENTE ACHAT".equals(p.getStatus())).count() + " en attente");
    }

    private void setupHistoryTable() {
        colHistoryDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colHistoryType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));
        colHistoryReference.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReference()));
        colHistoryProduct.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getProductName()));
        colHistoryQuantity.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getQuantity()));
        colHistoryUnit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUnit()));
        colHistoryBefore.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getStockBefore()));
        colHistoryAfter.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getStockAfter()));
        colHistoryUser.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUserName()));
        colHistoryNotes.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNotes()));

        colHistoryType.setCellFactory(tc -> new TableCell<StockMovementVO, String>() {
            @Override
            protected void updateItem(String type, boolean empty) {
                super.updateItem(type, empty);
                if (empty || type == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(type);
                    switch (type) {
                        case "📥 ENTRÉE" ->
                                setStyle("-fx-background-color: #d5f5e3; -fx-text-fill: #27ae60; -fx-font-weight: bold;");
                        case "📤 SORTIE" ->
                                setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                        case "✅ VALIDATION" -> setStyle("-fx-background-color: #d5f5e3; -fx-text-fill: #27ae60;");
                        case "🔄 AJUSTEMENT" -> setStyle("-fx-background-color: #ebf5fb; -fx-text-fill: #2980b9;");
                        default -> setStyle("");
                    }
                }
            }
        });

        historyTable.setItems(historyList);
    }

    private void setupHistoryFilters() {
        historyTypeFilter.getItems().addAll("Tous", "📥 ENTRÉE", "📤 SORTIE", "✅ VALIDATION", "🔄 AJUSTEMENT");
        historyTypeFilter.setValue("Tous");
        historyStartDate.setValue(LocalDate.now().minusDays(30));
        historyEndDate.setValue(LocalDate.now());

        historyTypeFilter.setOnAction(e -> filterHistory());
        historyStartDate.setOnAction(e -> filterHistory());
        historyEndDate.setOnAction(e -> filterHistory());
        historySearchField.textProperty().addListener((obs, old, val) -> filterHistory());
    }

    private void filterHistory() {
        String type = historyTypeFilter.getValue();
        LocalDate start = historyStartDate.getValue();
        LocalDate end = historyEndDate.getValue();
        String search = historySearchField.getText().toLowerCase();

        ObservableList<StockMovementVO> filtered = FXCollections.observableArrayList();
        for (StockMovementVO m : allHistoryList) {
            boolean matchesType = "Tous".equals(type) || m.getType().equals(type);
            boolean matchesDate = true;
            if (start != null && end != null && m.getMovementDate() != null) {
                LocalDate moveDate = m.getMovementDate().toLocalDate();
                matchesDate = !moveDate.isBefore(start) && !moveDate.isAfter(end);
            }
            boolean matchesSearch = search.isEmpty() ||
                    m.getReference().toLowerCase().contains(search) ||
                    m.getProductName().toLowerCase().contains(search) ||
                    (m.getNotes() != null && m.getNotes().toLowerCase().contains(search));

            if (matchesType && matchesDate && matchesSearch) {
                filtered.add(m);
            }
        }
        historyTable.setItems(filtered);
        updateHistoryStats(filtered);
    }

    private void updateHistoryStats(List<StockMovementVO> list) {
        long entries = list.stream().filter(m -> m.getType().contains("ENTRÉE") || m.getType().contains("VALIDATION")).count();
        long exits = list.stream().filter(m -> m.getType().contains("SORTIE")).count();
        long adjustments = list.stream().filter(m -> m.getType().contains("AJUSTEMENT")).count();

        historyTotalLabel.setText("Total: " + list.size());
        historyEntriesLabel.setText("📥 Entrées: " + entries);
        historyExitsLabel.setText("📤 Sorties: " + exits);
        historyAdjustmentsLabel.setText("🔄 Ajustements: " + adjustments);
    }

    private void setupSelectionListeners() {
        requestsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                loadRequestItems(sel);
                boolean canValidate = "EN_ATTENTE".equals(sel.getStatus());
                validateRequestBtn.setDisable(!canValidate);
                rejectRequestBtn.setDisable(!canValidate);
            } else {
                requestItemsList.clear();
                validateRequestBtn.setDisable(true);
                rejectRequestBtn.setDisable(true);
            }
        });

        receptionsTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            if (sel != null) {
                loadReceptionItems(sel);
                boolean canValidate = "EN_ATTENTE_SMP".equals(sel.getStatus()) || "Lait validé par Labo".equals(sel.getStatus());
                validateReceptionBtn.setDisable(!canValidate);
                rejectReceptionBtn.setDisable(!canValidate);
            } else {
                receptionItemsList.clear();
                validateReceptionBtn.setDisable(true);
                rejectReceptionBtn.setDisable(true);
            }
        });
    }

    // ==================== LOAD DATA ====================

    private void loadAllData() {
        loadStockData();
        loadRequestsData();
        loadReceptionsData();
        loadPurchaseRequestsData();
        loadHistoryData();
    }

    private void loadStockData() {
        stockList.clear();
        stockList.add(new StockItemVO("MP-LAIT-CRU", "Lait Cru de Collecte", "🥛 Lait cru",
                new BigDecimal("15000"), "L", new BigDecimal("5000"), "Cuve C1", "Ferme Benali", "18/04/2026 08:30"));
        stockList.add(new StockItemVO("MP-POUDRE-25", "Poudre de Lait 25kg", "🥛 Poudre",
                new BigDecimal("800"), "KG", new BigDecimal("1000"), "Magasin M2", "Farmel", "17/04/2026 14:15"));
        stockList.add(new StockItemVO("EMB-BOUT-1L", "Bouteille Lait 1L", "📦 Emballage",
                new BigDecimal("50000"), "PC", new BigDecimal("10000"), "Zone Z1", "General Emballage", "18/04/2026 09:00"));
        stockList.add(new StockItemVO("EMB-CAPS-1L", "Capsule Rouge 1L", "📦 Emballage",
                new BigDecimal("2000"), "PC", new BigDecimal("5000"), "Zone Z1", "General Emballage", "16/04/2026 11:20"));
        stockList.add(new StockItemVO("ING-FERMENT", "Ferments Lactiques", "🧪 Ingrédient",
                new BigDecimal("50"), "PC", new BigDecimal("20"), "Frigo F1", "Danisco", "18/04/2026 07:45"));
        stockList.add(new StockItemVO("ING-AROME-VAN", "Arôme Vanille", "🧪 Ingrédient",
                new BigDecimal("20"), "L", new BigDecimal("5"), "Frigo F1", "Firmenich", "17/04/2026 16:30"));
        stockList.add(new StockItemVO("CHIM-NETTOYANT", "Détergent CIP", "🧴 Chimique",
                new BigDecimal("200"), "L", new BigDecimal("100"), "Local tech", "Ecolab", "15/04/2026 10:00"));
    }

    private void loadRequestsData() {
        requestsList.clear();
        requestsList.add(new SupplyRequestVO("DA-240418-001", LocalDateTime.now().minusHours(2),
                "Ligne Lait et Lben", 3, "EN_ATTENTE"));
        requestsList.add(new SupplyRequestVO("DA-240418-002", LocalDateTime.now().minusHours(1),
                "Ligne Yaourt", 2, "EN_ATTENTE"));
        pendingRequestsLabel.setText(requestsList.size() + " demande(s) en attente");
    }

    private void loadRequestItems(SupplyRequestVO request) {
        requestItemsList.clear();
        if ("DA-240418-001".equals(request.getRequestNumber())) {
            requestItemsList.add(new RequestItemVO("Lait Cru", new BigDecimal("3000"), new BigDecimal("15000"), "✅ Disponible"));
            requestItemsList.add(new RequestItemVO("Bouteille 1L", new BigDecimal("3000"), new BigDecimal("50000"), "✅ Disponible"));
            requestItemsList.add(new RequestItemVO("Capsule 1L", new BigDecimal("3000"), new BigDecimal("2000"), "⚠️ Stock insuffisant"));
        } else {
            requestItemsList.add(new RequestItemVO("Lait Cru", new BigDecimal("2000"), new BigDecimal("15000"), "✅ Disponible"));
            requestItemsList.add(new RequestItemVO("Ferments", new BigDecimal("10"), new BigDecimal("50"), "✅ Disponible"));
        }
        boolean allAvailable = requestItemsList.stream().allMatch(i -> "✅ Disponible".equals(i.getAvailabilityStatus()));
        validationMessage.setText(allAvailable ? "" : "⚠️ Certains articles sont en stock insuffisant");
    }

    private void loadReceptionsData() {
        receptionsList.clear();
        receptionsList.add(new ReceptionVO("REC-240418-001", LocalDateTime.now().minusHours(3),
                "Lait cru", "Ferme Benali", "Lait validé par Labo"));
        receptionsList.add(new ReceptionVO("GR-240418-001", LocalDateTime.now().minusDays(1),
                "Emballage", "General Emballage", "EN_ATTENTE_SMP"));
        pendingReceptionsLabel.setText(receptionsList.size() + " réception(s) en attente");
    }

    private void loadReceptionItems(ReceptionVO reception) {
        receptionItemsList.clear();
        if ("REC-240418-001".equals(reception.getReceptionNumber())) {
            receptionItemsList.add(new ReceptionItemVO("Lait Cru de Collecte", new BigDecimal("5000"), "L", "LOT-240418", "✅ Conforme"));
        } else {
            receptionItemsList.add(new ReceptionItemVO("Bouteille Lait 1L", new BigDecimal("10000"), "PC", "LOT-B2401", "✅ Conforme"));
            receptionItemsList.add(new ReceptionItemVO("Capsule Rouge 1L", new BigDecimal("10000"), "PC", "LOT-C2401", "✅ Conforme"));
        }
    }

    private void loadPurchaseRequestsData() {
        purchaseRequestsList.clear();

        // EN ATTENTE COMPTA - Waiting for Comptabilité validation
        purchaseRequestsList.add(new PurchaseRequestVO("DA-240418-001", LocalDateTime.now().minusHours(2),
                "URGENT", 2, new BigDecimal("45000"), "EN ATTENTE COMPTA"));
        purchaseRequestsList.add(new PurchaseRequestVO("DA-240418-002", LocalDateTime.now().minusHours(1),
                "NORMAL", 3, new BigDecimal("125000"), "EN ATTENTE COMPTA"));

        // VALIDÉ COMPTA - Approved by Comptabilité, waiting for Achat
        purchaseRequestsList.add(new PurchaseRequestVO("DA-240417-001", LocalDateTime.now().minusDays(1),
                "URGENT", 2, new BigDecimal("85000"), "VALIDÉ COMPTA"));
        // COMMANDE CRÉÉE - Purchase order created by Achat
        purchaseRequestsList.add(new PurchaseRequestVO("DA-240415-001", LocalDateTime.now().minusDays(3),
                "TRÈS URGENT", 1, new BigDecimal("45000"), "COMMANDE CRÉÉE"));

        // REFUSÉ COMPTA - Rejected by Comptabilité
        purchaseRequestsList.add(new PurchaseRequestVO("DA-240414-001", LocalDateTime.now().minusDays(4),
                "NORMAL", 2, new BigDecimal("32000"), "REFUSÉ COMPTA"));

        purchaseRequestsTable.setItems(purchaseRequestsList);
        purchaseStatsLabel.setText(purchaseRequestsList.size() + " demande(s) - " +
                purchaseRequestsList.stream().filter(p -> "EN ATTENTE COMPTA".equals(p.getStatus())).count() + " en attente Compta");
    }

    private void loadHistoryData() {
        allHistoryList.clear();
        allHistoryList.add(new StockMovementVO(LocalDateTime.now().minusHours(2), "📥 ENTRÉE", "REC-240418-001",
                "Lait Cru de Collecte", new BigDecimal("5000"), "L", new BigDecimal("10000"), new BigDecimal("15000"),
                "Ahmed Reception", "Réception ferme Benali - Lot: LOT-240418"));
        allHistoryList.add(new StockMovementVO(LocalDateTime.now().minusHours(3), "📤 SORTIE", "DA-240418-001",
                "Lait Cru", new BigDecimal("3000"), "L", new BigDecimal("18000"), new BigDecimal("15000"),
                "SMP Manager", "Livraison ligne Lait et Lben"));
        allHistoryList.add(new StockMovementVO(LocalDateTime.now().minusHours(4), "📤 SORTIE", "DA-240418-001",
                "Bouteille 1L", new BigDecimal("3000"), "PC", new BigDecimal("53000"), new BigDecimal("50000"),
                "SMP Manager", "Livraison ligne Lait et Lben"));
        allHistoryList.add(new StockMovementVO(LocalDateTime.now().minusDays(1), "✅ VALIDATION", "GR-240417-001",
                "Poudre de Lait 25kg", new BigDecimal("2000"), "KG", new BigDecimal("500"), new BigDecimal("2500"),
                "Karim SMP", "Validation réception Farmel - Lot: LOT-P2401"));
        allHistoryList.add(new StockMovementVO(LocalDateTime.now().minusDays(1), "📥 ENTRÉE", "GR-240417-001",
                "Bouteille Lait 1L", new BigDecimal("10000"), "PC", new BigDecimal("40000"), new BigDecimal("50000"),
                "Mohamed Reception", "Réception General Emballage - Lot: LOT-B2401"));
        allHistoryList.add(new StockMovementVO(LocalDateTime.now().minusDays(2), "🔄 AJUSTEMENT", "INV-240416-001",
                "Capsule Rouge 1L", new BigDecimal("-500"), "PC", new BigDecimal("2500"), new BigDecimal("2000"),
                "SMP Manager", "Ajustement inventaire - capsules endommagées"));
        allHistoryList.add(new StockMovementVO(LocalDateTime.now().minusDays(2), "📤 SORTIE", "DA-240416-001",
                "Ferments Lactiques", new BigDecimal("10"), "PC", new BigDecimal("60"), new BigDecimal("50"),
                "SMP Manager", "Livraison ligne Yaourt"));
        allHistoryList.add(new StockMovementVO(LocalDateTime.now().minusDays(3), "✅ VALIDATION", "REC-240415-001",
                "Lait Cru de Collecte", new BigDecimal("8000"), "L", new BigDecimal("7000"), new BigDecimal("15000"),
                "SMP Manager", "Validation labo - Ferme El Waha"));
        filterHistory();
    }

    private void showUserInfo() {
        userLabel.setText("👤 " + SessionManager.getCurrentUserFullName() + " (SMP)");
    }

    // ==================== ACTIONS ====================

    @FXML
    private void handleRefreshStock() {
        loadStockData();
        stockSearchField.clear();
        AlertUtil.showInfo("Actualisé", "Stock mis à jour");
    }

    @FXML
    private void handleValidateRequest() {
        SupplyRequestVO selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        AlertUtil.showInfo("Validation", "Demande " + selected.getRequestNumber() + " validée !\n\n✅ Stock décrémenté");
        selected.setStatus("VALIDE");
        requestsTable.refresh();
        loadStockData();
        loadHistoryData();
    }

    @FXML
    private void handleRejectRequest() {
        SupplyRequestVO selected = requestsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        AlertUtil.showInfo("Refus", "Demande " + selected.getRequestNumber() + " refusée");
        requestsList.remove(selected);
        pendingRequestsLabel.setText(requestsList.size() + " demande(s) en attente");
    }

    @FXML
    private void handleValidateReception() {
        ReceptionVO selected = receptionsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        AlertUtil.showInfo("Validation", "Réception " + selected.getReceptionNumber() + " validée !\n\n✅ Stock augmenté");
        receptionsList.remove(selected);
        pendingReceptionsLabel.setText(receptionsList.size() + " réception(s) en attente");
        loadStockData();
        loadHistoryData();
    }

    @FXML
    private void handleRejectReception() {
        ReceptionVO selected = receptionsTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        AlertUtil.showInfo("Refus", "Réception " + selected.getReceptionNumber() + " refusée");
        receptionsList.remove(selected);
        pendingReceptionsLabel.setText(receptionsList.size() + " réception(s) en attente");
    }

    @FXML
    private void handleCreatePurchaseRequest() {
        handleOpenPrForm();
    }

    @FXML
    private void handleNewPurchaseRequest() {
        handleOpenPrForm();
    }

    @FXML
    private void handleClearPrFilters() {
        prStatusFilter.setValue("Tous");
        prUrgencyFilter.setValue("Tous");
        prSearchField.clear();
    }

    @FXML
    private void handleOpenPrForm() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/purchase_request_form.fxml"));
            Parent root = loader.load();

            // Get the controller and set the callback for when form is submitted
            PurchaseRequestFormController formController = loader.getController();
            formController.setOnSubmitCallback(this::addPurchaseRequest);

            Stage stage = new Stage();
            stage.setTitle("Nouvelle Demande d'Achat");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(stockTable.getScene().getWindow());
            stage.showAndWait();

        } catch (IOException e) {
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le formulaire");
            e.printStackTrace();
        }
    }

    private void addPurchaseRequest(PurchaseRequestVO request) {
        // Set status to EN ATTENTE COMPTA (goes to Comptabilité, not Achat)
        request.setStatus("EN ATTENTE COMPTA");
        purchaseRequestsList.add(0, request);
        purchaseRequestsTable.setItems(purchaseRequestsList);
        filterPurchaseRequests();

        AlertUtil.showInfo("Demande envoyée",
                "Demande d'achat " + request.getRequestNumber() + " créée !\n\n" +
                        "📤 Envoyée au service COMPTABILITÉ pour validation financière.\n\n" +
                        "Statut: EN ATTENTE COMPTA");
    }

    @FXML
    private void handleClearHistoryFilters() {
        historyTypeFilter.setValue("Tous");
        historyStartDate.setValue(LocalDate.now().minusDays(30));
        historyEndDate.setValue(LocalDate.now());
        historySearchField.clear();
    }

    @FXML
    private void handleRefreshHistory() {
        loadHistoryData();
    }

    // ==================== VO CLASSES ====================

    public static class StockItemVO {
        private final String sku, name, category, unit, location, supplier, lastUpdate;
        private final BigDecimal currentStock, minStock;

        public StockItemVO(String sku, String name, String category, BigDecimal currentStock, String unit, BigDecimal minStock, String location, String supplier, String lastUpdate) {
            this.sku = sku;
            this.name = name;
            this.category = category;
            this.currentStock = currentStock;
            this.unit = unit;
            this.minStock = minStock;
            this.location = location;
            this.supplier = supplier;
            this.lastUpdate = lastUpdate;
        }

        public String getSku() {
            return sku;
        }

        public String getName() {
            return name;
        }

        public String getCategory() {
            return category;
        }

        public BigDecimal getCurrentStock() {
            return currentStock;
        }

        public String getUnit() {
            return unit;
        }

        public BigDecimal getMinStock() {
            return minStock;
        }

        public String getLocation() {
            return location;
        }

        public String getSupplier() {
            return supplier;
        }

        public String getLastUpdate() {
            return lastUpdate;
        }
    }

    public static class SupplyRequestVO {
        private final String requestNumber, productionLine;
        private final LocalDateTime requestDate;
        private final int itemCount;
        private String status;

        public SupplyRequestVO(String requestNumber, LocalDateTime requestDate, String productionLine, int itemCount, String status) {
            this.requestNumber = requestNumber;
            this.requestDate = requestDate;
            this.productionLine = productionLine;
            this.itemCount = itemCount;
            this.status = status;
        }

        public String getRequestNumber() {
            return requestNumber;
        }

        public LocalDateTime getRequestDate() {
            return requestDate;
        }

        public String getFormattedDate() {
            return requestDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }

        public String getProductionLine() {
            return productionLine;
        }

        public int getItemCount() {
            return itemCount;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public static class RequestItemVO {
        private final String materialName, availabilityStatus;
        private final BigDecimal quantityRequested, quantityAvailable;

        public RequestItemVO(String materialName, BigDecimal quantityRequested, BigDecimal quantityAvailable, String availabilityStatus) {
            this.materialName = materialName;
            this.quantityRequested = quantityRequested;
            this.quantityAvailable = quantityAvailable;
            this.availabilityStatus = availabilityStatus;
        }

        public String getMaterialName() {
            return materialName;
        }

        public BigDecimal getQuantityRequested() {
            return quantityRequested;
        }

        public BigDecimal getQuantityAvailable() {
            return quantityAvailable;
        }

        public String getAvailabilityStatus() {
            return availabilityStatus;
        }
    }

    public static class ReceptionVO {
        private final String receptionNumber, type, supplier, status;
        private final LocalDateTime receptionDate;

        public ReceptionVO(String receptionNumber, LocalDateTime receptionDate, String type, String supplier, String status) {
            this.receptionNumber = receptionNumber;
            this.receptionDate = receptionDate;
            this.type = type;
            this.supplier = supplier;
            this.status = status;
        }

        public String getReceptionNumber() {
            return receptionNumber;
        }

        public LocalDateTime getReceptionDate() {
            return receptionDate;
        }

        public String getFormattedDate() {
            return receptionDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }

        public String getType() {
            return type;
        }

        public String getSupplier() {
            return supplier;
        }

        public String getStatus() {
            return status;
        }
    }

    public static class ReceptionItemVO {
        private final String materialName, unit, batchNumber, qualityStatus;
        private final BigDecimal quantity;

        public ReceptionItemVO(String materialName, BigDecimal quantity, String unit, String batchNumber, String qualityStatus) {
            this.materialName = materialName;
            this.quantity = quantity;
            this.unit = unit;
            this.batchNumber = batchNumber;
            this.qualityStatus = qualityStatus;
        }

        public String getMaterialName() {
            return materialName;
        }

        public BigDecimal getQuantity() {
            return quantity;
        }

        public String getUnit() {
            return unit;
        }

        public String getBatchNumber() {
            return batchNumber;
        }

        public String getQualityStatus() {
            return qualityStatus;
        }
    }

    public static class PurchaseRequestVO {
        private final String requestNumber, urgency;
        private final LocalDateTime requestDate;
        private final int itemCount;
        private final BigDecimal totalAmount;
        private String status;

        public PurchaseRequestVO(String requestNumber, LocalDateTime requestDate, String urgency,
                                 int itemCount, BigDecimal totalAmount, String status) {
            this.requestNumber = requestNumber;
            this.requestDate = requestDate;
            this.urgency = urgency;
            this.itemCount = itemCount;
            this.totalAmount = totalAmount;
            this.status = status;
        }

        public String getRequestNumber() {
            return requestNumber;
        }

        public LocalDateTime getRequestDate() {
            return requestDate;
        }

        public String getFormattedDate() {
            return requestDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }

        public String getUrgency() {
            return urgency;
        }

        public int getItemCount() {
            return itemCount;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }
    }

    public static class StockMovementVO {
        private final LocalDateTime movementDate;
        private final String type, reference, productName, unit, userName, notes;
        private final BigDecimal quantity, stockBefore, stockAfter;

        public StockMovementVO(LocalDateTime movementDate, String type, String reference, String productName,
                               BigDecimal quantity, String unit, BigDecimal stockBefore, BigDecimal stockAfter,
                               String userName, String notes) {
            this.movementDate = movementDate;
            this.type = type;
            this.reference = reference;
            this.productName = productName;
            this.quantity = quantity;
            this.unit = unit;
            this.stockBefore = stockBefore;
            this.stockAfter = stockAfter;
            this.userName = userName;
            this.notes = notes;
        }

        public LocalDateTime getMovementDate() {
            return movementDate;
        }

        public String getFormattedDate() {
            return movementDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        }

        public String getType() {
            return type;
        }

        public String getReference() {
            return reference;
        }

        public String getProductName() {
            return productName;
        }

        public BigDecimal getQuantity() {
            return quantity;
        }

        public String getUnit() {
            return unit;
        }

        public BigDecimal getStockBefore() {
            return stockBefore;
        }

        public BigDecimal getStockAfter() {
            return stockAfter;
        }

        public String getUserName() {
            return userName;
        }

        public String getNotes() {
            return notes;
        }
    }
}