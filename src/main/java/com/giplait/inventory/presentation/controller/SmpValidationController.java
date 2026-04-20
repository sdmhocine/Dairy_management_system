package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.application.service.VoucherService;
import com.giplait.inventory.application.service.security.PermissionService;
import com.giplait.inventory.application.service.security.PermissionServiceImpl;
import com.giplait.inventory.application.service.supplychain.reception.GoodsReceptionService;
import com.giplait.inventory.domain.model.GoodsReception;
import com.giplait.inventory.domain.model.GoodsReceptionLine;
import com.giplait.inventory.domain.model.Voucher;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Stage;
import javafx.util.converter.BigDecimalStringConverter;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SmpValidationController {

    @FXML private TableView<GoodsReception> pendingReceptionTable;
    @FXML private TableColumn<GoodsReception, String> colReceptionNumber;
    @FXML private TableColumn<GoodsReception, String> colDate;
    @FXML private TableColumn<GoodsReception, String> colType;
    @FXML private TableColumn<GoodsReception, String> colSupplier;
    @FXML private TableColumn<GoodsReception, Integer> colItemCount;

    @FXML private TableView<GoodsReceptionLine> linesTable;
    @FXML private TableColumn<GoodsReceptionLine, String> colLineSku;
    @FXML private TableColumn<GoodsReceptionLine, String> colLineName;
    @FXML private TableColumn<GoodsReceptionLine, BigDecimal> colLineReceived;
    @FXML private TableColumn<GoodsReceptionLine, BigDecimal> colLineAccepted;
    @FXML private TableColumn<GoodsReceptionLine, BigDecimal> colLineRejected;
    @FXML private TableColumn<GoodsReceptionLine, String> colLineBatch;
    @FXML private TableColumn<GoodsReceptionLine, String> colLineCondition;

    @FXML private TextArea commentsArea;
    @FXML private TextArea rejectionReasonArea;
    @FXML private Label infoLabel;

    @FXML private Button validateAcceptButton;
    @FXML private Button validateRejectButton;
    @FXML private Button validatePartialButton;

    private final GoodsReceptionService receptionService = new GoodsReceptionService();
    private final PermissionService permissionService = PermissionServiceImpl.getInstance();
    private final ObservableList<GoodsReception> pendingReceptions = FXCollections.observableArrayList();
    private final ObservableList<GoodsReceptionLine> currentLines = FXCollections.observableArrayList();

    private GoodsReception selectedReception;

    @FXML
    public void initialize() {
        checkPermissions();
        setupReceptionTable();
        setupLinesTable();
        setupSelectionListener();
        loadPendingReceptions();
    }

    private void checkPermissions() {
        boolean canValidate = permissionService.canValidateSmp() || permissionService.isAdmin();
        validateAcceptButton.setDisable(!canValidate);
        validateRejectButton.setDisable(!canValidate);
        validatePartialButton.setDisable(!canValidate);

        if (!canValidate) {
            infoLabel.setText("🔒 Mode consultation seule - Vous ne pouvez pas valider");
            infoLabel.setStyle("-fx-text-fill: #e67e22; -fx-font-weight: bold;");
        }
    }

    private void setupReceptionTable() {
        colReceptionNumber.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getReceptionNumber()));
        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getReceptionDate()
                        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        colType.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getReceptionType().getLabel()));
        colSupplier.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getSupplierName()));
        colItemCount.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getLines().size()));

        pendingReceptionTable.setItems(pendingReceptions);
    }

    private void setupLinesTable() {
        colLineSku.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getProductSku()));
        colLineName.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getProductName()));
        colLineReceived.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getQuantityReceived()));
        colLineBatch.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getBatchNumber()));
        colLineCondition.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getConditionLabel()));

        colLineAccepted.setCellValueFactory(data -> {
            if (data.getValue().getQuantityAccepted() == null) {
                data.getValue().setQuantityAccepted(data.getValue().getQuantityReceived());
            }
            return new SimpleObjectProperty<>(data.getValue().getQuantityAccepted());
        });
        colLineAccepted.setCellFactory(TextFieldTableCell.forTableColumn(new BigDecimalStringConverter()));
        colLineAccepted.setEditable(true);
        colLineAccepted.setOnEditCommit(event -> {
            GoodsReceptionLine line = event.getRowValue();
            BigDecimal newValue = event.getNewValue();
            if (newValue.compareTo(line.getQuantityReceived()) <= 0) {
                line.setQuantityAccepted(newValue);
                line.setQuantityRejected(line.getQuantityReceived().subtract(newValue));
            } else {
                AlertUtil.showError("Erreur", "La quantité acceptée ne peut pas dépasser la quantité reçue");
            }
            linesTable.refresh();
        });

        colLineRejected.setCellValueFactory(data ->
                new SimpleObjectProperty<>(data.getValue().getQuantityRejected()));

        linesTable.setItems(currentLines);
        linesTable.setEditable(true);
    }

    private void setupSelectionListener() {
        pendingReceptionTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selection) -> {
            selectedReception = selection;
            if (selection != null) {
                loadReceptionLines(selection);
            } else {
                currentLines.clear();
            }
        });
    }

    private void loadPendingReceptions() {
        List<GoodsReception> receptions = receptionService.getPendingValidations();
        pendingReceptions.setAll(receptions);

        if (receptions.isEmpty()) {
            infoLabel.setText("✅ Aucune réception en attente de validation");
            infoLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        } else {
            infoLabel.setText("📋 " + receptions.size() + " réception(s) en attente");
            infoLabel.setStyle("-fx-text-fill: #3498db; -fx-font-weight: bold;");
        }
    }

    private void loadReceptionLines(GoodsReception reception) {
        GoodsReception fullReception = receptionService.getReceptionById(reception.getId());
        if (fullReception != null) {
            currentLines.setAll(fullReception.getLines());
            currentLines.forEach(line -> {
                if (line.getQuantityAccepted() == null) {
                    line.setQuantityAccepted(line.getQuantityReceived());
                    line.setQuantityRejected(BigDecimal.ZERO);
                }
            });
        }
    }




    @FXML
    private void handleValidateReject() {
        if (selectedReception == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner une réception");
            return;
        }

        String reason = rejectionReasonArea.getText();
        if (reason == null || reason.trim().isEmpty()) {
            AlertUtil.showWarning("Motif requis", "Veuillez indiquer le motif du rejet");
            return;
        }

        for (GoodsReceptionLine line : currentLines) {
            line.setQuantityAccepted(BigDecimal.ZERO);
            line.setQuantityRejected(line.getQuantityReceived());
            line.setStatus(GoodsReceptionLine.LineStatus.REFUSE);
        }

        executeValidation(GoodsReception.Status.REFUSE, "REFUSÉ: " + reason);
    }

    @FXML
    private void handleValidatePartial() {
        if (selectedReception == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner une réception");
            return;
        }

        boolean hasAccepted = false;
        boolean hasRejected = false;

        for (GoodsReceptionLine line : currentLines) {
            if (line.getQuantityRejected().compareTo(BigDecimal.ZERO) > 0) {
                hasRejected = true;
                line.setStatus(GoodsReceptionLine.LineStatus.ACCEPTE_PARTIEL);
            } else {
                hasAccepted = true;
                line.setStatus(GoodsReceptionLine.LineStatus.ACCEPTE);
            }
        }

        String comments = commentsArea.getText();
        if (hasRejected && (comments == null || comments.trim().isEmpty())) {
            AlertUtil.showWarning("Commentaire requis",
                    "Veuillez indiquer le motif des quantités refusées dans les commentaires");
            return;
        }

        GoodsReception.Status finalStatus = hasAccepted && hasRejected ?
                GoodsReception.Status.ACCEPTE_PARTIEL :
                (hasAccepted ? GoodsReception.Status.ACCEPTE : GoodsReception.Status.REFUSE);

        executeValidation(finalStatus, comments);
    }

    private void executeValidation(GoodsReception.Status decision, String comments) {
        boolean confirm = AlertUtil.showConfirmation("Confirmation SMP",
                "Voulez-vous vraiment valider cette réception ?\n\n" +
                        "Réception: " + selectedReception.getReceptionNumber() + "\n" +
                        "Fournisseur: " + selectedReception.getSupplierName());

        if (!confirm) return;

        try {
            List<GoodsReceptionLine> validatedLines = new ArrayList<>(currentLines);
            receptionService.validateReception(selectedReception.getId(), decision, comments, validatedLines);

            AlertUtil.showInfo("Validation effectuée", "Réception " + selectedReception.getReceptionNumber() + " validée");

            loadPendingReceptions();
            currentLines.clear();
            commentsArea.clear();
            rejectionReasonArea.clear();
            selectedReception = null;

        } catch (Exception e) {
            AlertUtil.showError("Erreur de validation", e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadPendingReceptions();
        currentLines.clear();
        commentsArea.clear();
        rejectionReasonArea.clear();
    }

    @FXML
    private void handleClose() {
        ((Stage) pendingReceptionTable.getScene().getWindow()).close();
    }

    // In SmpValidationController.java

    @FXML
    private void handleValidateAccept() {
        if (selectedReception == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner une réception");
            return;
        }

        for (GoodsReceptionLine line : currentLines) {
            line.setQuantityAccepted(line.getQuantityReceived());
            line.setQuantityRejected(BigDecimal.ZERO);
            line.setStatus(GoodsReceptionLine.LineStatus.ACCEPTE);
        }

        executeValidation(GoodsReception.Status.ACCEPTE, "Accepté intégralement par SMP");

        // ==================== GENERATE VOUCHER ====================
        generateGoodsReceptionVoucher();
        // =========================================================
    }

    private void generateGoodsReceptionVoucher() {
        Map<String, Object> voucherData = new HashMap<>();
        voucherData.put("receptionNumber", selectedReception.getReceptionNumber());
        voucherData.put("supplierName", selectedReception.getSupplierName());
        voucherData.put("receptionType", selectedReception.getReceptionType().getLabel());
        voucherData.put("deliveryNote", selectedReception.getDeliveryNoteNumber());

        // Build items list
        List<Map<String, Object>> items = new ArrayList<>();
        for (GoodsReceptionLine line : currentLines) {
            Map<String, Object> item = new HashMap<>();
            item.put("sku", line.getProductSku());
            item.put("name", line.getProductName());
            item.put("quantity", line.getQuantityAccepted());
            item.put("unit", line.getUnit());
            item.put("batch", line.getBatchNumber());
            items.add(item);
        }
        voucherData.put("items", items);

        VoucherService voucherService = new VoucherService();
        Voucher voucher = voucherService.generateGoodsReceptionVoucher(
                selectedReception.getId(),
                selectedReception.getReceptionNumber(),
                voucherData
        );

        if (voucher != null) {
            AlertUtil.showInfo("Bon généré",
                    "Bon de validation SMP N° " + voucher.getVoucherNumber() + " généré avec succès !\n\n" +
                            "Emplacement: " + voucher.getFilePath());
        }
    }

}