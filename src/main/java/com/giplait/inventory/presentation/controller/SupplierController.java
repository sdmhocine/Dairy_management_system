package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.dto.SupplierDTO;
import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.application.service.SupplierService;
import com.giplait.inventory.domain.model.User;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class SupplierController {

    @FXML private TableView<SupplierDTO> supplierTable;
    @FXML private TableColumn<SupplierDTO, String> colCode;
    @FXML private TableColumn<SupplierDTO, String> colName;
    @FXML private TableColumn<SupplierDTO, String> colContact;
    @FXML private TableColumn<SupplierDTO, String> colPhone;
    @FXML private TableColumn<SupplierDTO, String> colEmail;
    @FXML private TableColumn<SupplierDTO, String> colCity;
    @FXML private TableColumn<SupplierDTO, Integer> colLeadTime;

    @FXML private TextField searchField;
    @FXML private Button addButton;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button refreshButton;

    private final SupplierService supplierService = new SupplierService();
    private ObservableList<SupplierDTO> supplierList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSearchListener();
        setupSelectionListener();
        loadSuppliers();
        applyRoleRestrictions();
    }

    private void setupTableColumns() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactPerson"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colCity.setCellValueFactory(new PropertyValueFactory<>("city"));
        colLeadTime.setCellValueFactory(new PropertyValueFactory<>("leadTimeDays"));

        colCode.setCellFactory(tc -> new TableCell<SupplierDTO, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #2c3e50;");
                }
            }
        });
    }

    private void setupSearchListener() {
        searchField.textProperty().addListener((obs, old, newVal) -> filterSuppliers());
    }

    private void setupSelectionListener() {
        supplierTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            boolean hasSelection = newVal != null;
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });
    }

    private void applyRoleRestrictions() {
        boolean canModify = SessionManager.isAdmin() || SessionManager.isAchat();

        addButton.setDisable(!canModify);
        editButton.setDisable(true);
        deleteButton.setDisable(true);

        if (!canModify) {
            if (SessionManager.isReception()) {
                supplierTable.setPlaceholder(new Label("📦 Réceptionnaire\nAccès aux fournisseurs en consultation"));
            } else if (SessionManager.isProduction()) {
                supplierTable.setPlaceholder(new Label("🏭 Production\nAccès aux fournisseurs en consultation"));
            } else if (SessionManager.isSmp()) {
                supplierTable.setPlaceholder(new Label("📊 SMP\nAccès aux fournisseurs en consultation"));
            }
        }
    }

    private void loadSuppliers() {
        List<SupplierDTO> suppliers = supplierService.getAllActiveSuppliers();
        supplierList.setAll(suppliers);
        supplierTable.setItems(supplierList);
    }

    private void filterSuppliers() {
        String searchTerm = searchField.getText().trim();
        List<SupplierDTO> filtered;

        if (searchTerm.isEmpty()) {
            filtered = supplierService.getAllActiveSuppliers();
        } else {
            filtered = supplierService.searchSuppliers(searchTerm);
        }

        supplierList.setAll(filtered);
        supplierTable.setItems(supplierList);
    }

    @FXML
    private void handleAdd() {
        if (!SessionManager.canManageSuppliers()) {
            AlertUtil.showWarning("Accès refusé",
                    "Vous n'avez pas les droits pour ajouter un fournisseur.\n" +
                            "Seul l'administrateur peut gérer les fournisseurs.");
            return;
        }
        showSupplierForm(null);
    }

    @FXML
    private void handleEdit() {
        if (!SessionManager.canManageSuppliers()) {
            AlertUtil.showWarning("Accès refusé",
                    "Vous n'avez pas les droits pour modifier un fournisseur.\n" +
                            "Seul l'administrateur peut gérer les fournisseurs.");
            return;
        }
        SupplierDTO selected = supplierTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showSupplierForm(selected);
        }
    }

    @FXML
    private void handleDelete() {
        if (!SessionManager.canManageSuppliers()) {
            AlertUtil.showWarning("Accès refusé",
                    "Vous n'avez pas les droits pour supprimer un fournisseur.\n" +
                            "Seul l'administrateur peut gérer les fournisseurs.");
            return;
        }
        SupplierDTO selected = supplierTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        boolean confirm = AlertUtil.showConfirmation("Confirmation",
                "Voulez-vous vraiment supprimer le fournisseur " + selected.getName() + " ?\n\nCette action est irréversible.");

        if (confirm) {
            boolean deleted = supplierService.deleteSupplier(selected.getId());
            if (deleted) {
                loadSuppliers();
                AlertUtil.showInfo("Succès", "Fournisseur supprimé avec succès");
            } else {
                AlertUtil.showError("Erreur", "Impossible de supprimer le fournisseur");
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadSuppliers();
        searchField.clear();
        AlertUtil.showInfo("Actualisation", "La liste des fournisseurs a été actualisée");
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) supplierTable.getScene().getWindow();
        stage.close();
    }

    private void showSupplierForm(SupplierDTO supplier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/supplier_form.fxml"));
            Parent root = loader.load();

            SupplierFormController controller = loader.getController();
            controller.setSupplier(supplier);
            controller.setSupplierService(supplierService);

            Stage stage = new Stage();
            stage.setTitle(supplier == null ? "Nouveau fournisseur" : "Modifier fournisseur");
            stage.setScene(new Scene(root, 650, 600));
            stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            stage.initOwner(supplierTable.getScene().getWindow());
            stage.showAndWait();

            loadSuppliers();

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le formulaire");
        }
    }

    public void setReadOnly(boolean readOnly) {
        System.out.println("🔧 [SupplierController] setReadOnly appelé avec: " + readOnly);
        if (readOnly) {
            addButton.setDisable(true);
            editButton.setDisable(true);
            deleteButton.setDisable(true);
        } else {
            addButton.setDisable(!SessionManager.isAdmin());
            editButton.setDisable(true);
            deleteButton.setDisable(true);
        }
    }
}