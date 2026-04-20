package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.dto.SupplierDTO;
import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.application.service.SupplierService;
import com.giplait.inventory.application.service.supplychain.reception.GoodsReceptionService;
import com.giplait.inventory.domain.model.GoodsReception;
import com.giplait.inventory.domain.model.GoodsReceptionLine;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;

public class GoodsReceptionFormController {

    // Header fields
    @FXML private ComboBox<SupplierDTO> supplierCombo;
    @FXML private ComboBox<String> receptionTypeCombo;
    @FXML private TextField deliveryNoteField;
    @FXML private TextField invoiceField;
    @FXML private TextField vehiclePlateField;
    @FXML private TextField driverNameField;
    @FXML private CheckBox certificateCheck;
    @FXML private TextField certificateNumberField;
    @FXML private TextArea notesArea;

    // Line items table
    @FXML private TableView<GoodsReceptionLine> linesTable;
    @FXML private TableColumn<GoodsReceptionLine, String> colSku;
    @FXML private TableColumn<GoodsReceptionLine, String> colName;
    @FXML private TableColumn<GoodsReceptionLine, String> colCategory;
    @FXML private TableColumn<GoodsReceptionLine, BigDecimal> colQuantity;
    @FXML private TableColumn<GoodsReceptionLine, String> colUnit;
    @FXML private TableColumn<GoodsReceptionLine, String> colBatch;

    // Line item form
    @FXML private TextField skuField;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private TextField quantityField;
    @FXML private ComboBox<String> unitCombo;
    @FXML private TextField batchField;
    @FXML private DatePicker expiryPicker;
    @FXML private ComboBox<String> conditionCombo;
    @FXML private TextField unitPriceField;

    @FXML private Button addLineButton;
    @FXML private Button removeLineButton;
    @FXML private Label errorLabel;

    private final GoodsReceptionService receptionService = new GoodsReceptionService();
    private final SupplierService supplierService = new SupplierService();
    private final ObservableList<GoodsReceptionLine> lineItems = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupReceptionTypes();
        setupCategories();
        setupUnits();
        setupConditions();
        loadSuppliers();
        setupLinesTable();
        setupCertificateToggle();
    }

    private void setupReceptionTypes() {
        receptionTypeCombo.getItems().addAll(
                "Emballage", "Poudre de lait", "Ingrédient",
                "Pièce de rechange", "Produit chimique", "Autre"
        );
        receptionTypeCombo.setValue("Emballage");
    }

    private void setupCategories() {
        categoryCombo.getItems().addAll(
                "MP - Matière Première", "EMB - Emballage", "PR - Pièce Rechange",
                "ING - Ingrédient", "CHIM - Produit Chimique", "AUTRE - Autre"
        );
        categoryCombo.setValue("EMB - Emballage");
    }

    private void setupUnits() {
        unitCombo.getItems().addAll("PC", "KG", "L", "UNITE", "CARTON", "PALETTE");
        unitCombo.setValue("PC");
    }

    private void setupConditions() {
        conditionCombo.getItems().addAll("BON - Bon état", "ENDOMMAGE - Endommagé", "AVARIE - Avarie");
        conditionCombo.setValue("BON - Bon état");
    }

    private void loadSuppliers() {
        ObservableList<SupplierDTO> suppliers = FXCollections.observableArrayList(supplierService.getAllActiveSuppliers());
        supplierCombo.setItems(suppliers);
        supplierCombo.setConverter(new StringConverter<SupplierDTO>() {
            @Override
            public String toString(SupplierDTO s) {
                return s != null ? s.getCode() + " - " + s.getName() : "";
            }
            @Override
            public SupplierDTO fromString(String s) { return null; }
        });
        if (!suppliers.isEmpty()) supplierCombo.setValue(suppliers.get(0));
    }

    private void setupLinesTable() {
        colSku.setCellValueFactory(new PropertyValueFactory<>("productSku"));
        colName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colCategory.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getProductCategory().getLabel()));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantityReceived"));
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colBatch.setCellValueFactory(new PropertyValueFactory<>("batchNumber"));

        linesTable.setItems(lineItems);

        linesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            removeLineButton.setDisable(sel == null);
        });
    }

    private void setupCertificateToggle() {
        certificateNumberField.setDisable(true);
        certificateCheck.selectedProperty().addListener((obs, old, checked) -> {
            certificateNumberField.setDisable(!checked);
            if (!checked) certificateNumberField.clear();
        });
    }

    @FXML
    private void handleAddLine() {
        if (!validateLineForm()) return;

        GoodsReceptionLine line = new GoodsReceptionLine();
        line.setLineNumber(lineItems.size() + 1);
        line.setProductSku(skuField.getText().trim().toUpperCase());
        line.setProductName(nameField.getText().trim());
        line.setProductCategory(parseCategory(categoryCombo.getValue()));
        line.setQuantityReceived(new BigDecimal(quantityField.getText()));
        line.setQuantityDeclared(new BigDecimal(quantityField.getText()));
        line.setUnit(parseUnit(unitCombo.getValue()));
        line.setBatchNumber(batchField.getText().trim());
        line.setExpiryDate(expiryPicker.getValue());
        line.setCondition(parseCondition(conditionCombo.getValue()));

        if (!unitPriceField.getText().isEmpty()) {
            line.setUnitPrice(new BigDecimal(unitPriceField.getText()));
        }

        lineItems.add(line);
        clearLineForm();
    }

    private boolean validateLineForm() {
        if (skuField.getText().trim().isEmpty()) {
            errorLabel.setText("SKU requis");
            return false;
        }
        if (nameField.getText().trim().isEmpty()) {
            errorLabel.setText("Nom du produit requis");
            return false;
        }
        if (quantityField.getText().trim().isEmpty()) {
            errorLabel.setText("Quantité requise");
            return false;
        }
        try {
            new BigDecimal(quantityField.getText());
        } catch (NumberFormatException e) {
            errorLabel.setText("Quantité invalide");
            return false;
        }
        return true;
    }

    private void clearLineForm() {
        skuField.clear();
        nameField.clear();
        quantityField.clear();
        batchField.clear();
        expiryPicker.setValue(null);
        unitPriceField.clear();
        errorLabel.setText("");
    }

    @FXML
    private void handleRemoveLine() {
        GoodsReceptionLine selected = linesTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            lineItems.remove(selected);
            // Renumber remaining lines
            for (int i = 0; i < lineItems.size(); i++) {
                lineItems.get(i).setLineNumber(i + 1);
            }
        }
    }

    @FXML
    private void handleSave() {
        if (!validateHeaderForm()) return;
        if (lineItems.isEmpty()) {
            errorLabel.setText("Ajoutez au moins un article");
            return;
        }

        try {
            GoodsReception reception = new GoodsReception();
            reception.setSupplierId(supplierCombo.getValue().getId());
            reception.setReceptionType(parseReceptionType(receptionTypeCombo.getValue()));
            reception.setDeliveryNoteNumber(deliveryNoteField.getText().trim());
            reception.setInvoiceNumber(invoiceField.getText().trim());
            reception.setVehiclePlate(vehiclePlateField.getText().trim());
            reception.setDriverName(driverNameField.getText().trim());
            reception.setHasCertificate(certificateCheck.isSelected());
            reception.setCertificateNumber(certificateNumberField.getText().trim());
            reception.setNotes(notesArea.getText().trim());
            reception.setLines(lineItems);
            reception.setReceivedBy(SessionManager.getCurrentUser().getId());

            GoodsReception saved = receptionService.createReception(reception);

            if (saved != null) {
                AlertUtil.showInfo("Succès",
                        "Réception enregistrée!\nN° " + saved.getReceptionNumber() +
                                "\n" + lineItems.size() + " article(s)\nStatut: En attente SMP");
                closeWindow();
            } else {
                errorLabel.setText("Erreur d'enregistrement");
            }
        } catch (Exception e) {
            errorLabel.setText("Erreur: " + e.getMessage());
        }
    }

    private boolean validateHeaderForm() {
        if (supplierCombo.getValue() == null) {
            errorLabel.setText("Sélectionnez un fournisseur");
            return false;
        }
        return true;
    }

    @FXML
    private void handleCancel() {
        closeWindow();
    }

    private void closeWindow() {
        ((Stage) supplierCombo.getScene().getWindow()).close();
    }

    // Helper parsing methods
    private GoodsReception.ReceptionType parseReceptionType(String value) {
        if (value.contains("Emballage")) return GoodsReception.ReceptionType.EMBALLAGE;
        if (value.contains("Poudre")) return GoodsReception.ReceptionType.POUDRE_LAIT;
        if (value.contains("Ingrédient")) return GoodsReception.ReceptionType.INGREDIENT;
        if (value.contains("Pièce")) return GoodsReception.ReceptionType.PIECE_RECHANGE;
        if (value.contains("chimique")) return GoodsReception.ReceptionType.PRODUIT_CHIMIQUE;
        return GoodsReception.ReceptionType.AUTRE;
    }

    private GoodsReceptionLine.ProductCategory parseCategory(String value) {
        if (value.startsWith("MP")) return GoodsReceptionLine.ProductCategory.MP;
        if (value.startsWith("EMB")) return GoodsReceptionLine.ProductCategory.EMB;
        if (value.startsWith("PR")) return GoodsReceptionLine.ProductCategory.PR;
        if (value.startsWith("ING")) return GoodsReceptionLine.ProductCategory.ING;
        if (value.startsWith("CHIM")) return GoodsReceptionLine.ProductCategory.CHIM;
        return GoodsReceptionLine.ProductCategory.AUTRE;
    }

    private String parseUnit(String value) {
        return value.split(" ")[0];
    }

    private GoodsReceptionLine.Condition parseCondition(String value) {
        if (value.startsWith("BON")) return GoodsReceptionLine.Condition.BON;
        if (value.startsWith("ENDOMMAGE")) return GoodsReceptionLine.Condition.ENDOMMAGE;
        return GoodsReceptionLine.Condition.AVARIE;
    }
}