package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.VoucherService;
import com.giplait.inventory.application.service.supplychain.reception.MilkReceptionService;
import com.giplait.inventory.domain.model.MilkAnalysis;
import com.giplait.inventory.domain.model.MilkReception;
import com.giplait.inventory.domain.model.Voucher;
import com.giplait.inventory.domain.service.QualityStandardPolicy;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class LabAnalysisController {

    @FXML private Label receptionNumberLabel;
    @FXML private Label supplierLabel;
    @FXML private Label volumeLabel;
    @FXML private Label dateLabel;
    @FXML private Label complianceLabel;

    @FXML private TextField fatField;
    @FXML private TextField proteinField;
    @FXML private TextField acidityField;
    @FXML private TextField densityField;
    @FXML private TextField phField;

    @FXML private CheckBox antibioticsCheck;
    @FXML private TextArea rejectionReasonArea;
    @FXML private TextArea notesArea;

    @FXML private Button checkComplianceButton;
    @FXML private Button submitButton;
    @FXML private Button validateAcceptButton;
    @FXML private Button validateRejectButton;
    @FXML private Button cancelButton;

    private MilkReception reception;
    private final MilkReceptionService receptionService = new MilkReceptionService();
    private MilkAnalysis currentAnalysis;

    // Indique si l'analyse a déjà été soumise (mode validation uniquement)
    private boolean analysisSubmitted = false;

    public void setReception(MilkReception reception) {
        this.reception = reception;
        initDisplay();
    }

    private void initDisplay() {
        receptionNumberLabel.setText(reception.getReceptionNumber());
        supplierLabel.setText(reception.getSupplierName());
        volumeLabel.setText(String.format("%.2f L", reception.getMeasuredVolume()));
        dateLabel.setText(reception.getReceptionDate().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));

        // État initial des boutons
        validateAcceptButton.setDisable(true);
        validateRejectButton.setDisable(true);
    }

    @FXML
    private void handleCheckCompliance() {
        if (analysisSubmitted) {
            AlertUtil.showWarning("Action impossible",
                    "L'analyse a déjà été soumise. Utilisez les boutons de validation.");
            return;
        }

        try {
            MilkAnalysis analysis = captureForm();
            boolean isCompliant = QualityStandardPolicy.checkRawMilkCompliance(analysis);

            updateComplianceUI(isCompliant);

            // Pré-remplir le motif de rejet si non conforme
            if (!isCompliant) {
                String reason = QualityStandardPolicy.getNonComplianceReason(analysis);
                rejectionReasonArea.setText(reason);
            } else {
                rejectionReasonArea.clear();
            }

            currentAnalysis = analysis;
            currentAnalysis.setIsCompliant(isCompliant);

            // Activer le bouton de soumission
            submitButton.setDisable(false);

        } catch (NumberFormatException e) {
            AlertUtil.showError("Format Invalide",
                    "Veuillez vérifier les saisies numériques (utilisez le point comme séparateur décimal).");
        }
    }

    private void updateComplianceUI(boolean compliant) {
        if (compliant) {
            complianceLabel.setText("✅ CONFORME");
            complianceLabel.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                    "-fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
            rejectionReasonArea.setDisable(true);
        } else {
            complianceLabel.setText("❌ NON CONFORME");
            complianceLabel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; " +
                    "-fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 5;");
            rejectionReasonArea.setDisable(false);
        }
    }

    @FXML
    private void handleSubmitAnalysis() {
        if (currentAnalysis == null) {
            AlertUtil.showWarning("Action requise",
                    "Veuillez d'abord vérifier la conformité de l'échantillon.");
            return;
        }

        if (analysisSubmitted) {
            AlertUtil.showWarning("Action impossible",
                    "Cette analyse a déjà été soumise.");
            return;
        }

        // Validation du motif de rejet pour les lots non conformes
        if (!currentAnalysis.getIsCompliant()) {
            String reason = rejectionReasonArea.getText();
            if (reason == null || reason.trim().isEmpty()) {
                AlertUtil.showWarning("Donnée manquante",
                        "Le motif de rejet est obligatoire pour un lait non conforme.");
                return;
            }
            currentAnalysis.setRejectionReason(reason.trim());
        }



        try {
            currentAnalysis.setNotes(notesArea.getText());

            // Sauvegarde en base de données
            currentAnalysis = receptionService.submitAnalysis(currentAnalysis);

            AlertUtil.showInfo("Analyse Enregistrée",
                    "Analyse n° " + currentAnalysis.getAnalysisNumber() + " enregistrée avec succès.\n\n" +
                            "Statut: " + (currentAnalysis.getIsCompliant() ? "CONFORME" : "NON CONFORME"));

            // Passage en mode validation
            analysisSubmitted = true;

            // Désactiver les champs d'édition et le bouton de vérification
            setFieldsEditable(false);
            checkComplianceButton.setDisable(true);
            submitButton.setDisable(true);

            // Activer les boutons de validation finale
            validateAcceptButton.setDisable(!currentAnalysis.getIsCompliant());
            validateRejectButton.setDisable(false);

        } catch (Exception e) {
            AlertUtil.showError("Erreur Système",
                    "Impossible de sauvegarder l'analyse : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setFieldsEditable(boolean editable) {
        fatField.setEditable(editable);
        proteinField.setEditable(editable);
        acidityField.setEditable(editable);
        densityField.setEditable(editable);
        phField.setEditable(editable);
        antibioticsCheck.setDisable(!editable);
        notesArea.setEditable(editable);
    }

    // In LabAnalysisController.java - when lab technician validates the analysis

    @FXML
    private void handleValidateAccept() {
        if (currentAnalysis == null || currentAnalysis.getId() == null) {
            AlertUtil.showWarning("Attention", "Veuillez d'abord enregistrer l'analyse");
            return;
        }

        boolean confirm = AlertUtil.showConfirmation("Confirmation",
                "Valider ce lait comme CONFORME ?\n\n" +
                        "Le lait sera transféré dans le stock de matière première.");

        if (confirm) {
            receptionService.validateAnalysis(currentAnalysis.getId(), true, "Accepté après analyse");

            // ==================== GENERATE VOUCHER ====================
            generateMilkReceptionVoucher();
            // =========================================================

            AlertUtil.showInfo("Succès", "Lait accepté et transféré au stock\nBon de réception généré !");
            closeWindow();
        }
    }

    private void generateMilkReceptionVoucher() {
        Map<String, Object> voucherData = new HashMap<>();
        voucherData.put("receptionNumber", reception.getReceptionNumber());
        voucherData.put("supplierName", reception.getSupplierName());
        voucherData.put("vehiclePlate", reception.getVehiclePlate());
        voucherData.put("driverName", reception.getDriverName());
        voucherData.put("declaredVolume", reception.getDeclaredVolume());
        voucherData.put("measuredVolume", reception.getMeasuredVolume());
        voucherData.put("temperature", reception.getTemperature());
        voucherData.put("fatContent", currentAnalysis.getFatContent());
        voucherData.put("proteinContent", currentAnalysis.getProteinContent());
        voucherData.put("acidity", currentAnalysis.getAcidity());
        voucherData.put("ph", currentAnalysis.getPh());
        voucherData.put("antibiotics", currentAnalysis.getAntibiotics());
        voucherData.put("isCompliant", currentAnalysis.getIsCompliant());

        VoucherService voucherService = new VoucherService();
        Voucher voucher = voucherService.generateMilkReceptionVoucher(
                reception.getId(),
                reception.getReceptionNumber(),
                voucherData
        );

        if (voucher != null) {
            AlertUtil.showInfo("Bon généré",
                    "Bon de réception N° " + voucher.getVoucherNumber() + " généré avec succès !\n\n" +
                            "Emplacement: " + voucher.getFilePath());
        }
    }



    @FXML
    private void handleValidateReject() {
        if (!analysisSubmitted || currentAnalysis == null) {
            AlertUtil.showWarning("Action impossible",
                    "L'analyse doit d'abord être soumise avant validation.");
            return;
        }

        String reason = rejectionReasonArea.getText();
        if (reason == null || reason.trim().isEmpty()) {
            reason = "Refusé par le laboratoire (motif non spécifié)";
        }

        executeValidation(false, reason);
    }

    private void executeValidation(boolean accepted, String comment) {
        String action = accepted ? "ACCEPTER" : "REJETER";
        String confirmationMessage = accepted
                ? "Confirmez-vous l'ACCEPTATION définitive de ce lot ?\n\n" +
                  "Le lait sera transféré dans le stock de matière première."
                : "Confirmez-vous le REJET définitif de ce lot ?\n\n" +
                  "Motif: " + comment + "\n\n" +
                  "Cette action est IRRÉVERSIBLE.";

        if (AlertUtil.showConfirmation("Décision Finale - " + action, confirmationMessage)) {
            try {
                receptionService.validateAnalysis(currentAnalysis.getId(), accepted, comment);

                AlertUtil.showInfo("Validation Effectuée",
                        "Le lot " + reception.getReceptionNumber() + " a été " +
                                (accepted ? "ACCEPTÉ" : "REFUSÉ") + ".");

                closeWindow();
            } catch (Exception e) {
                AlertUtil.showError("Erreur de Validation",
                        "La validation a échoué : " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private MilkAnalysis captureForm() {
        MilkAnalysis analysis = new MilkAnalysis();
        analysis.setReceptionId(reception.getId());
        analysis.setFatContent(parseDecimal(fatField.getText()));
        analysis.setProteinContent(parseDecimal(proteinField.getText()));
        analysis.setAcidity(parseDecimal(acidityField.getText()));
        analysis.setDensity(parseDecimal(densityField.getText()));
        analysis.setPh(parseDecimal(phField.getText()));
        analysis.setAntibiotics(antibioticsCheck.isSelected());
        return analysis;
    }

    private BigDecimal parseDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return new BigDecimal(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @FXML
    private void handleCancel() {
        if (analysisSubmitted) {
            // Si l'analyse est déjà soumise, on peut fermer sans confirmation
            closeWindow();
        } else if (currentAnalysis != null) {
            // Demander confirmation si des données ont été saisies
            boolean confirm = AlertUtil.showConfirmation("Annuler l'analyse",
                    "Des données ont été saisies. Voulez-vous vraiment annuler ?");
            if (confirm) {
                closeWindow();
            }
        } else {
            closeWindow();
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
}