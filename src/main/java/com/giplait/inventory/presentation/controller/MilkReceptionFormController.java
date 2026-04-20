package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.dto.SupplierDTO;
import com.giplait.inventory.application.service.SupplierService;
import com.giplait.inventory.application.service.supplychain.reception.MilkReceptionService;
import com.giplait.inventory.domain.model.MilkReception;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.math.BigDecimal;

public class MilkReceptionFormController {

    @FXML private ComboBox<SupplierDTO> supplierCombo;
    @FXML private TextField vehiclePlateField;
    @FXML private TextField driverNameField;
    @FXML private TextField declaredVolumeField;
    @FXML private TextField measuredVolumeField;
    @FXML private TextField temperatureField;
    @FXML private TextArea notesArea;
    @FXML private Label errorLabel;

    private final MilkReceptionService receptionService = new MilkReceptionService();
    private final SupplierService supplierService = new SupplierService();
    private final ObservableList<SupplierDTO> suppliers = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loadSuppliers();
        setupSupplierCombo();
    }

    private void loadSuppliers() {
        suppliers.setAll(supplierService.getAllActiveSuppliers());
    }

    private void setupSupplierCombo() {
        supplierCombo.setItems(suppliers);
        supplierCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(SupplierDTO supplier) {
                return supplier != null ? supplier.getCode() + " - " + supplier.getName() : "";
            }

            @Override
            public SupplierDTO fromString(String string) {
                return null;
            }
        });

        if (!suppliers.isEmpty()) {
            supplierCombo.setValue(suppliers.getFirst());
        }
    }

    @FXML
    private void handleSave() {
        if (!validateForm()) {
            return;
        }

        try {
            MilkReception reception = new MilkReception();
            reception.setSupplierId(supplierCombo.getValue().getId());
            reception.setVehiclePlate(vehiclePlateField.getText().trim());
            reception.setDriverName(driverNameField.getText().trim());
            reception.setDeclaredVolume(new BigDecimal(declaredVolumeField.getText().trim()));
            reception.setMeasuredVolume(new BigDecimal(measuredVolumeField.getText().trim()));

            if (!temperatureField.getText().trim().isEmpty()) {
                reception.setTemperature(new BigDecimal(temperatureField.getText().trim()));
            }

            reception.setNotes(notesArea.getText().trim());

            MilkReception saved = receptionService.createReception(reception);

            if (saved != null) {
                AlertUtil.showInfo("Succès",
                        "Réception enregistrée avec succès !\n\n" +
                                "N° Réception: " + saved.getReceptionNumber() + "\n" +
                                "Fournisseur: " + supplierCombo.getValue().getName() + "\n" +
                                "Volume mesuré: " + saved.getMeasuredVolume() + " L\n\n" +
                                "Le lait est en attente d'analyse au laboratoire.");
                closeWindow();
            } else {
                errorLabel.setText("Erreur lors de l'enregistrement");
            }

        } catch (NumberFormatException e) {
            errorLabel.setText("Veuillez saisir des valeurs numériques valides");
        } catch (Exception e) {
            errorLabel.setText("Erreur: " + e.getMessage());
        }
    }

    private boolean validateForm() {
        if (supplierCombo.getValue() == null) {
            errorLabel.setText("Veuillez sélectionner un fournisseur");
            return false;
        }

        if (declaredVolumeField.getText().trim().isEmpty()) {
            errorLabel.setText("Veuillez saisir le volume déclaré");
            return false;
        }

        if (measuredVolumeField.getText().trim().isEmpty()) {
            errorLabel.setText("Veuillez saisir le volume mesuré");
            return false;
        }

        try {
            new BigDecimal(declaredVolumeField.getText().trim());
            new BigDecimal(measuredVolumeField.getText().trim());
        } catch (NumberFormatException e) {
            errorLabel.setText("Les volumes doivent être des nombres valides");
            return false;
        }

        return true;
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) supplierCombo.getScene().getWindow();
        stage.close();
    }
}