package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.application.service.VoucherService;
import com.giplait.inventory.application.service.supplychain.reception.MilkReceptionService;
import com.giplait.inventory.domain.model.MilkAnalysis;
import com.giplait.inventory.domain.model.MilkReception;
import com.giplait.inventory.domain.model.Voucher;
import com.giplait.inventory.domain.service.QualityStandardPolicy;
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
import java.util.HashMap;
import java.util.Map;

public class LabPendingAnalysisController {

    // ==================== LEFT SIDE: PENDING RECEPTIONS ====================
    @FXML private TableView<MilkReceptionVO> pendingReceptionTable;
    @FXML private TableColumn<MilkReceptionVO, String> colReceptionNumber;
    @FXML private TableColumn<MilkReceptionVO, String> colDate;
    @FXML private TableColumn<MilkReceptionVO, String> colSupplier;
    @FXML private TableColumn<MilkReceptionVO, BigDecimal> colVolume;
    @FXML private TableColumn<MilkReceptionVO, String> colStatus;
    @FXML private TableColumn<MilkReceptionVO, String> colReceivedBy;

    // ==================== RIGHT SIDE: ANALYSIS FORM ====================
    @FXML private Label selectedReceptionLabel;
    @FXML private Label receptionInfoLabel;

    @FXML private TextField fatField;
    @FXML private TextField proteinField;
    @FXML private TextField acidityField;
    @FXML private TextField densityField;
    @FXML private TextField phField;
    @FXML private CheckBox antibioticsCheck;

    @FXML private Label complianceLabel;
    @FXML private TextArea rejectionReasonArea;
    @FXML private TextArea notesArea;

    @FXML private Button checkComplianceButton;
    @FXML private Button submitAnalysisButton;
    @FXML private Button validateAcceptButton;
    @FXML private Button validateRejectButton;
    @FXML private Button generateVoucherButton;  // NEW BUTTON

    @FXML private Label pendingCountLabel;
    @FXML private Label analysisStatusLabel;

    private final MilkReceptionService receptionService = new MilkReceptionService();
    private final ObservableList<MilkReceptionVO> pendingList = FXCollections.observableArrayList();

    private MilkReceptionVO selectedReception;
    private MilkReception fullReception;
    private MilkAnalysis currentAnalysis;
    private boolean analysisSubmitted = false;
    private boolean testCompleted = false;  // Track if test is finalized (accepted or refused)
    private String finalDecision;  // "ACCEPTE" or "REFUSE"

    @FXML
    public void initialize() {
        setupReceptionTable();
        setupSelectionListener();
        checkPermissions();
        loadPendingReceptions();
        resetAnalysisForm();
    }

    private void setupReceptionTable() {
        colReceptionNumber.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReceptionNumber()));
        colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormattedDate()));
        colSupplier.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSupplierName()));
        colVolume.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getVolume()));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        colReceivedBy.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReceivedByName()));

        colStatus.setCellFactory(tc -> new TableCell<MilkReceptionVO, String>() {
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
                    } else if ("ECHANTILLONNE".equals(status)) {
                        setStyle("-fx-background-color: #ebf5fb; -fx-text-fill: #2980b9; -fx-font-weight: bold;");
                    }
                }
            }
        });

        pendingReceptionTable.setItems(pendingList);
    }

    private void setupSelectionListener() {
        pendingReceptionTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            selectedReception = sel;
            if (sel != null) {
                loadReceptionDetails(sel);
                selectedReceptionLabel.setText("Analyse pour: " + sel.getReceptionNumber());
                receptionInfoLabel.setText(String.format("%s | %s | %.0f L",
                        sel.getSupplierName(),
                        sel.getFormattedDate(),
                        sel.getVolume()));
                resetAnalysisForm();
                enableAnalysisFields(true);
            } else {
                selectedReceptionLabel.setText("Sélectionnez une réception");
                receptionInfoLabel.setText("");
                enableAnalysisFields(false);
            }
        });
    }

    private void checkPermissions() {
        boolean canAnalyze = SessionManager.canPerformLabAnalysis() || SessionManager.isAdmin();
        if (!canAnalyze) {
            enableAnalysisFields(false);
            analysisStatusLabel.setText("🔒 Mode consultation seule");
            analysisStatusLabel.setStyle("-fx-text-fill: #e67e22;");
        }
    }

    private void loadPendingReceptions() {
        pendingList.clear();

        // Sample data
        MilkReceptionVO r1 = new MilkReceptionVO();
        r1.setId(1L);
        r1.setReceptionNumber("REC-20240419-001");
        r1.setReceptionDate(LocalDateTime.now().minusHours(3));
        r1.setSupplierName("Ferme Laitière Benali");
        r1.setVolume(new BigDecimal("5000"));
        r1.setStatus("EN_ATTENTE");
        r1.setReceivedByName("Ahmed Reception");

        MilkReceptionVO r2 = new MilkReceptionVO();
        r2.setId(2L);
        r2.setReceptionNumber("REC-20240419-002");
        r2.setReceptionDate(LocalDateTime.now().minusHours(1));
        r2.setSupplierName("Coopérative El Waha");
        r2.setVolume(new BigDecimal("3500"));
        r2.setStatus("ECHANTILLONNE");
        r2.setReceivedByName("Ahmed Reception");

        pendingList.addAll(r1, r2);
        pendingCountLabel.setText(pendingList.size() + " réception(s) en attente");

        if (!pendingList.isEmpty()) {
            pendingReceptionTable.getSelectionModel().selectFirst();
        }
    }

    private void loadReceptionDetails(MilkReceptionVO vo) {
        fullReception = new MilkReception();
        fullReception.setId(vo.getId());
        fullReception.setReceptionNumber(vo.getReceptionNumber());
        fullReception.setSupplierName(vo.getSupplierName());
        fullReception.setMeasuredVolume(vo.getVolume());
        fullReception.setReceptionDate(vo.getReceptionDate());
    }

    private void resetAnalysisForm() {
        fatField.clear();
        proteinField.clear();
        acidityField.clear();
        densityField.clear();
        phField.clear();
        antibioticsCheck.setSelected(false);
        complianceLabel.setText("En attente d'analyse");
        complianceLabel.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-padding: 8 15; -fx-background-radius: 5;");
        rejectionReasonArea.clear();
        rejectionReasonArea.setDisable(true);
        notesArea.clear();

        checkComplianceButton.setDisable(false);
        submitAnalysisButton.setDisable(true);
        validateAcceptButton.setDisable(true);
        validateRejectButton.setDisable(true);
        generateVoucherButton.setDisable(true);  // Disabled until test completed

        analysisSubmitted = false;
        testCompleted = false;
        currentAnalysis = null;
        finalDecision = null;
    }

    private void enableAnalysisFields(boolean enable) {
        fatField.setDisable(!enable);
        proteinField.setDisable(!enable);
        acidityField.setDisable(!enable);
        densityField.setDisable(!enable);
        phField.setDisable(!enable);
        antibioticsCheck.setDisable(!enable);
        notesArea.setDisable(!enable);
        checkComplianceButton.setDisable(!enable);
    }

    @FXML
    private void handleCheckCompliance() {
        if (selectedReception == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner une réception");
            return;
        }

        try {
            MilkAnalysis analysis = captureForm();
            boolean isCompliant = QualityStandardPolicy.checkRawMilkCompliance(analysis);

            updateComplianceUI(isCompliant);

            if (!isCompliant) {
                String reason = QualityStandardPolicy.getNonComplianceReason(analysis);
                rejectionReasonArea.setText(reason);
                rejectionReasonArea.setDisable(false);
            } else {
                rejectionReasonArea.clear();
                rejectionReasonArea.setDisable(true);
            }

            currentAnalysis = analysis;
            currentAnalysis.setReceptionId(selectedReception.getId());
            currentAnalysis.setIsCompliant(isCompliant);

            submitAnalysisButton.setDisable(false);
            analysisStatusLabel.setText("✅ Analyse prête - Cliquez sur Soumettre");
            analysisStatusLabel.setStyle("-fx-text-fill: #27ae60;");

        } catch (NumberFormatException e) {
            AlertUtil.showError("Format Invalide", "Veuillez vérifier les saisies numériques");
        }
    }

    private void updateComplianceUI(boolean compliant) {
        if (compliant) {
            complianceLabel.setText("✅ CONFORME");
            complianceLabel.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
        } else {
            complianceLabel.setText("❌ NON CONFORME");
            complianceLabel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
        }
    }

    @FXML
    private void handleSubmitAnalysis() {
        if (currentAnalysis == null) {
            AlertUtil.showWarning("Action requise", "Veuillez d'abord vérifier la conformité");
            return;
        }

        if (!currentAnalysis.getIsCompliant()) {
            String reason = rejectionReasonArea.getText();
            if (reason == null || reason.trim().isEmpty()) {
                AlertUtil.showWarning("Donnée manquante", "Le motif de rejet est obligatoire pour un lait non conforme.");
                return;
            }
            currentAnalysis.setRejectionReason(reason.trim());
        }

        try {
            currentAnalysis.setNotes(notesArea.getText());
            currentAnalysis = receptionService.submitAnalysis(currentAnalysis);

            analysisSubmitted = true;
            enableAnalysisFields(false);
            checkComplianceButton.setDisable(true);
            submitAnalysisButton.setDisable(true);

            validateAcceptButton.setDisable(!currentAnalysis.getIsCompliant());
            validateRejectButton.setDisable(false);

            analysisStatusLabel.setText("📋 Analyse enregistrée - En attente de validation finale");
            analysisStatusLabel.setStyle("-fx-text-fill: #3498db;");

            AlertUtil.showInfo("Analyse Enregistrée",
                    "Analyse n° " + currentAnalysis.getAnalysisNumber() + " enregistrée.\n\n" +
                            "Statut: " + (currentAnalysis.getIsCompliant() ? "CONFORME" : "NON CONFORME"));

        } catch (Exception e) {
            AlertUtil.showError("Erreur Système", "Impossible de sauvegarder l'analyse : " + e.getMessage());
        }
    }

    @FXML
    private void handleValidateAccept() {
        if (!analysisSubmitted || currentAnalysis == null) {
            AlertUtil.showWarning("Action impossible", "L'analyse doit d'abord être soumise avant validation.");
            return;
        }

        boolean confirm = AlertUtil.showConfirmation("Confirmation",
                "Valider ce lait comme CONFORME ?\n\nLe lait sera transféré dans le stock de matière première.");

        if (confirm) {
            receptionService.validateAnalysis(currentAnalysis.getId(), true, "Accepté après analyse");

            testCompleted = true;
            finalDecision = "ACCEPTE";

            validateAcceptButton.setDisable(true);
            validateRejectButton.setDisable(true);
            generateVoucherButton.setDisable(false);  // ENABLE VOUCHER BUTTON

            analysisStatusLabel.setText("✅ Test terminé - Lait ACCEPTÉ. Cliquez sur 'Générer Bon'");
            analysisStatusLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");

            AlertUtil.showInfo("Succès", "Lait accepté et transféré au stock.\n\nCliquez sur 'Générer Bon' pour imprimer le bon de réception.");
        }
    }

    @FXML
    private void handleValidateReject() {
        if (!analysisSubmitted || currentAnalysis == null) {
            AlertUtil.showWarning("Action impossible", "L'analyse doit d'abord être soumise avant validation.");
            return;
        }

        String reason = rejectionReasonArea.getText();
        if (reason == null || reason.trim().isEmpty()) {
            reason = "Refusé par le laboratoire (motif non spécifié)";
        }

        boolean confirm = AlertUtil.showConfirmation("Confirmation",
                "REFUSER ce lot de lait ?\n\nMotif: " + reason + "\n\nCette action est IRRÉVERSIBLE.");

        if (confirm) {
            receptionService.validateAnalysis(currentAnalysis.getId(), false, reason);

            testCompleted = true;
            finalDecision = "REFUSE";

            validateAcceptButton.setDisable(true);
            validateRejectButton.setDisable(true);
            generateVoucherButton.setDisable(false);  // ENABLE VOUCHER BUTTON

            analysisStatusLabel.setText("❌ Test terminé - Lait REFUSÉ. Cliquez sur 'Générer Bon'");
            analysisStatusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

            AlertUtil.showInfo("Refus effectué", "Le lot a été REFUSÉ.\n\nCliquez sur 'Générer Bon' pour imprimer le bon de refus.");
        }
    }

    @FXML
    private void handleGenerateVoucher() {
        if (!testCompleted || selectedReception == null) {
            AlertUtil.showWarning("Action impossible", "Le test doit être terminé avant de générer un bon.");
            return;
        }

        Map<String, Object> voucherData = new HashMap<>();
        voucherData.put("receptionNumber", selectedReception.getReceptionNumber());
        voucherData.put("supplierName", selectedReception.getSupplierName());
        voucherData.put("measuredVolume", selectedReception.getVolume());
        voucherData.put("testResult", finalDecision);

        if (currentAnalysis != null) {
            voucherData.put("fatContent", currentAnalysis.getFatContent());
            voucherData.put("proteinContent", currentAnalysis.getProteinContent());
            voucherData.put("acidity", currentAnalysis.getAcidity());
            voucherData.put("ph", currentAnalysis.getPh());
            voucherData.put("antibiotics", currentAnalysis.getAntibiotics());
            voucherData.put("isCompliant", currentAnalysis.getIsCompliant());
            voucherData.put("rejectionReason", currentAnalysis.getRejectionReason());
        }

        VoucherService voucherService = new VoucherService();
        Voucher voucher = voucherService.generateMilkReceptionVoucher(
                selectedReception.getId(),
                selectedReception.getReceptionNumber(),
                voucherData
        );

        if (voucher != null) {
            boolean print = AlertUtil.showConfirmation("Bon généré",
                    "Bon N° " + voucher.getVoucherNumber() + " généré avec succès !\n\n" +
                            "Emplacement: " + voucher.getFilePath() + "\n\n" +
                            "Voulez-vous imprimer le bon maintenant ?");

            if (print) {
                // Open PDF or send to printer
                AlertUtil.showInfo("Impression", "Impression du bon en cours...");
            }

            // Remove from pending list
            pendingList.remove(selectedReception);
            pendingCountLabel.setText(pendingList.size() + " réception(s) en attente");
            resetAnalysisForm();

            if (!pendingList.isEmpty()) {
                pendingReceptionTable.getSelectionModel().selectFirst();
            } else {
                selectedReceptionLabel.setText("Aucune réception en attente");
                receptionInfoLabel.setText("");
            }
        }
    }

    private MilkAnalysis captureForm() {
        MilkAnalysis analysis = new MilkAnalysis();
        analysis.setFatContent(parseDecimal(fatField.getText()));
        analysis.setProteinContent(parseDecimal(proteinField.getText()));
        analysis.setAcidity(parseDecimal(acidityField.getText()));
        analysis.setDensity(parseDecimal(densityField.getText()));
        analysis.setPh(parseDecimal(phField.getText()));
        analysis.setAntibiotics(antibioticsCheck.isSelected());
        return analysis;
    }

    private BigDecimal parseDecimal(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        try {
            return new BigDecimal(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @FXML
    private void handleRefresh() {
        loadPendingReceptions();
        resetAnalysisForm();
    }

    @FXML
    private void handleClose() {
        ((Stage) pendingReceptionTable.getScene().getWindow()).close();
    }

    // VO Class
    public static class MilkReceptionVO {
        private Long id;
        private String receptionNumber;
        private LocalDateTime receptionDate;
        private String supplierName;
        private BigDecimal volume;
        private String status;
        private String receivedByName;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }

        public String getReceptionNumber() { return receptionNumber; }
        public void setReceptionNumber(String receptionNumber) { this.receptionNumber = receptionNumber; }

        public LocalDateTime getReceptionDate() { return receptionDate; }
        public void setReceptionDate(LocalDateTime receptionDate) { this.receptionDate = receptionDate; }

        public String getFormattedDate() {
            return receptionDate != null ? receptionDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "";
        }

        public String getSupplierName() { return supplierName; }
        public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

        public BigDecimal getVolume() { return volume; }
        public void setVolume(BigDecimal volume) { this.volume = volume; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public String getReceivedByName() { return receivedByName; }
        public void setReceivedByName(String receivedByName) { this.receivedByName = receivedByName; }
    }
}