package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.dto.SupplierDTO;
import com.giplait.inventory.application.service.SupplierService;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class SupplierFormController {

    @FXML private TextField codeField;
    @FXML private TextField nameField;
    @FXML private TextField contactField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextArea addressArea;
    @FXML private TextField cityField;
    @FXML private TextField countryField;
    @FXML private TextField taxNumberField;
    @FXML private ComboBox<String> paymentTermsCombo;
    @FXML private TextField leadTimeField;
    @FXML private CheckBox activeCheckBox;
    @FXML private Label errorLabel;

    private SupplierDTO supplier;
    private SupplierService supplierService;
    private boolean isEditMode = false;

    @FXML
    public void initialize() {
        if (paymentTermsCombo != null) {
            paymentTermsCombo.getItems().addAll(
                    "30 jours", "45 jours", "60 jours", "À réception", "Espèces", "Chèque"
            );
            paymentTermsCombo.setValue("30 jours");
        }

        if (countryField != null) {
            countryField.setText("Algeria");
        }

        if (leadTimeField != null) {
            leadTimeField.setText("7");
        }

        if (activeCheckBox != null) {
            activeCheckBox.setSelected(true);
        }
    }

    public void setSupplier(SupplierDTO supplier) {
        this.supplier = supplier;
        if (supplier != null) {
            isEditMode = true;
            loadSupplierData();
        }
    }

    public void setSupplierService(SupplierService supplierService) {
        this.supplierService = supplierService;
    }

    private void loadSupplierData() {
        if (codeField != null) codeField.setText(supplier.getCode());
        if (nameField != null) nameField.setText(supplier.getName());
        if (contactField != null) contactField.setText(supplier.getContactPerson());
        if (phoneField != null) phoneField.setText(supplier.getPhone());
        if (emailField != null) emailField.setText(supplier.getEmail());
        if (addressArea != null) addressArea.setText(supplier.getAddress());
        if (cityField != null) cityField.setText(supplier.getCity());
        if (countryField != null) countryField.setText(supplier.getCountry());
        if (taxNumberField != null) taxNumberField.setText(supplier.getTaxNumber());
        if (paymentTermsCombo != null) paymentTermsCombo.setValue(supplier.getPaymentTerms());
        if (leadTimeField != null) leadTimeField.setText(supplier.getLeadTimeDays() != null ? supplier.getLeadTimeDays().toString() : "7");
        if (activeCheckBox != null) activeCheckBox.setSelected(supplier.isActive());

        if (codeField != null) codeField.setDisable(true);
    }

    @FXML
    private void handleSave() {
        // ✅ Vérification avec null safety
        if (nameField == null || nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            if (errorLabel != null) errorLabel.setText("Le nom du fournisseur est requis");
            return;
        }

        try {
            if (supplier == null) {
                supplier = new SupplierDTO();
            }

            if (!isEditMode) {
                String code = (codeField != null && codeField.getText() != null) ? codeField.getText().trim().toUpperCase() : "";
                if (code.isEmpty()) {
                    long count = supplierService.count() + 1;
                    code = String.format("SUP-%04d", count);
                    if (codeField != null) codeField.setText(code);
                }

                final String finalCode = code;
                boolean codeExists = supplierService.getAllSuppliers().stream()
                        .anyMatch(s -> s.getCode() != null && s.getCode().equals(finalCode));

                if (codeExists) {
                    if (errorLabel != null) errorLabel.setText("Le code fournisseur existe déjà");
                    return;
                }
                supplier.setCode(code);
            }

            supplier.setName(nameField.getText().trim());
            if (contactField != null && contactField.getText() != null) supplier.setContactPerson(contactField.getText().trim());
            if (phoneField != null && phoneField.getText() != null) supplier.setPhone(phoneField.getText().trim());
            if (emailField != null && emailField.getText() != null) supplier.setEmail(emailField.getText().trim());
            if (addressArea != null && addressArea.getText() != null) supplier.setAddress(addressArea.getText().trim());
            if (cityField != null && cityField.getText() != null) supplier.setCity(cityField.getText().trim());
            if (countryField != null && countryField.getText() != null) supplier.setCountry(countryField.getText().trim());
            if (taxNumberField != null && taxNumberField.getText() != null) supplier.setTaxNumber(taxNumberField.getText().trim());
            if (paymentTermsCombo != null) supplier.setPaymentTerms(paymentTermsCombo.getValue());
            if (leadTimeField != null && leadTimeField.getText() != null) supplier.setLeadTimeDays(Integer.parseInt(leadTimeField.getText().trim()));
            if (activeCheckBox != null) supplier.setActive(activeCheckBox.isSelected());

            SupplierDTO result;
            if (isEditMode) {
                result = supplierService.updateSupplier(supplier);
            } else {
                result = supplierService.createSupplier(supplier);
            }

            if (result != null) {
                AlertUtil.showInfo("Succès", isEditMode ? "Fournisseur modifié" : "Fournisseur créé");
                closeWindow();
            } else {
                if (errorLabel != null) errorLabel.setText("Erreur lors de l'enregistrement");
            }

        } catch (NumberFormatException e) {
            if (errorLabel != null) errorLabel.setText("Délai de livraison invalide");
        } catch (IllegalArgumentException e) {
            if (errorLabel != null) errorLabel.setText(e.getMessage());
        } catch (Exception e) {
            if (errorLabel != null) errorLabel.setText("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}