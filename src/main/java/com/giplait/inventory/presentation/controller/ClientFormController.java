package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.dto.ClientDTO;
import com.giplait.inventory.application.service.ClientService;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;

public class ClientFormController {

    @FXML private TextField codeField;
    @FXML private TextField nameField;
    @FXML private TextField contactField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextArea addressArea;
    @FXML private TextField cityField;
    @FXML private TextField zipCodeField;
    @FXML private TextField countryField;
    @FXML private TextField taxNumberField;
    @FXML private ComboBox<String> paymentTermsCombo;
    @FXML private TextField creditLimitField;
    @FXML private CheckBox activeCheckBox;
    @FXML private Label errorLabel;

    private ClientDTO client;
    private ClientService clientService;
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

        if (creditLimitField != null) {
            creditLimitField.setText("0");
        }

        if (activeCheckBox != null) {
            activeCheckBox.setSelected(true);
        }

        if (codeField != null) {
            codeField.setDisable(false);
        }
    }

    public void setClient(ClientDTO client) {
        this.client = client;
        if (client != null) {
            isEditMode = true;
            loadClientData();
        }
    }

    public void setClientService(ClientService clientService) {
        this.clientService = clientService;
    }

    private void loadClientData() {
        if (codeField != null) codeField.setText(client.getCode());
        if (nameField != null) nameField.setText(client.getName());
        if (contactField != null) contactField.setText(client.getContactPerson());
        if (phoneField != null) phoneField.setText(client.getPhone());
        if (emailField != null) emailField.setText(client.getEmail());
        if (addressArea != null) addressArea.setText(client.getAddress());
        if (cityField != null) cityField.setText(client.getCity());
        if (zipCodeField != null) zipCodeField.setText(client.getZipCode());
        if (countryField != null) countryField.setText(client.getCountry());
        if (taxNumberField != null) taxNumberField.setText(client.getTaxNumber());
        if (paymentTermsCombo != null) paymentTermsCombo.setValue(client.getPaymentTerms());
        if (creditLimitField != null) creditLimitField.setText(client.getCreditLimit() != null ? client.getCreditLimit().toString() : "0");
        if (activeCheckBox != null) activeCheckBox.setSelected(client.isActive());

        if (codeField != null) codeField.setDisable(true);
    }

    @FXML
    private void handleSave() {
        // ✅ Vérification null safety
        if (nameField == null || nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            if (errorLabel != null) errorLabel.setText("Le nom du client est requis");
            return;
        }

        try {
            if (client == null) {
                client = new ClientDTO();
            }

            if (!isEditMode) {
                String code = (codeField != null && codeField.getText() != null) ? codeField.getText().trim().toUpperCase() : "";
                if (code.isEmpty()) {
                    long count = clientService.count() + 1;
                    code = String.format("CLT-%04d", count);
                    if (codeField != null) codeField.setText(code);
                }

                final String finalCode = code;
                boolean codeExists = clientService.getAllClients().stream()
                        .anyMatch(c -> c.getCode() != null && c.getCode().equals(finalCode));

                if (codeExists) {
                    if (errorLabel != null) errorLabel.setText("Le code client existe déjà");
                    return;
                }
                client.setCode(code);
            }

            client.setName(nameField.getText().trim());
            if (contactField != null && contactField.getText() != null) client.setContactPerson(contactField.getText().trim());
            if (phoneField != null && phoneField.getText() != null) client.setPhone(phoneField.getText().trim());
            if (emailField != null && emailField.getText() != null) client.setEmail(emailField.getText().trim());
            if (addressArea != null && addressArea.getText() != null) client.setAddress(addressArea.getText().trim());
            if (cityField != null && cityField.getText() != null) client.setCity(cityField.getText().trim());
            if (zipCodeField != null && zipCodeField.getText() != null) client.setZipCode(zipCodeField.getText().trim());
            if (countryField != null && countryField.getText() != null) client.setCountry(countryField.getText().trim());
            if (taxNumberField != null && taxNumberField.getText() != null) client.setTaxNumber(taxNumberField.getText().trim());
            if (paymentTermsCombo != null) client.setPaymentTerms(paymentTermsCombo.getValue());

            if (creditLimitField != null && creditLimitField.getText() != null && !creditLimitField.getText().trim().isEmpty()) {
                client.setCreditLimit(new BigDecimal(creditLimitField.getText().trim()));
            }

            if (activeCheckBox != null) client.setActive(activeCheckBox.isSelected());

            ClientDTO result;
            if (isEditMode) {
                result = clientService.updateClient(client);
            } else {
                result = clientService.createClient(client);
            }

            if (result != null) {
                AlertUtil.showInfo("Succès", isEditMode ? "Client modifié" : "Client créé");
                closeWindow();
            } else {
                if (errorLabel != null) errorLabel.setText("Erreur lors de l'enregistrement");
            }

        } catch (NumberFormatException e) {
            if (errorLabel != null) errorLabel.setText("Limite de crédit invalide");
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