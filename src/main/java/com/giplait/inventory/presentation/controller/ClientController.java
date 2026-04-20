package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.dto.ClientDTO;
import com.giplait.inventory.application.service.ClientService;
import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.domain.model.User;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;

public class ClientController {

    @FXML private TableView<ClientDTO> clientTable;
    @FXML private TableColumn<ClientDTO, String> colCode, colName, colContact, colPhone, colEmail, colCity, colPaymentTerms;
    @FXML private TextField searchField;
    @FXML private Button editButton, deleteButton;
    @FXML private Button addButton;

    private final ClientService clientService = new ClientService();
    private ObservableList<ClientDTO> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSearchListener();
        setupSelectionListener();
        loadClients();
        applyRoleRestrictions();
    }

    private void setupTableColumns() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactPerson"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colCity.setCellValueFactory(new PropertyValueFactory<>("city"));
        colPaymentTerms.setCellValueFactory(new PropertyValueFactory<>("paymentTerms"));

        colPaymentTerms.setCellFactory(column -> new TableCell<ClientDTO, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.contains("Espèces")) setStyle("-fx-text-fill: #166534; -fx-font-weight: bold;");
                    else if (item.contains("60 jours")) setStyle("-fx-text-fill: #991b1b; -fx-font-weight: bold;");
                }
            }
        });
    }

    private void setupSearchListener() {
        FilteredList<ClientDTO> filteredData = new FilteredList<>(masterData, p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(client -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerCaseFilter = newValue.toLowerCase();
                return client.getName().toLowerCase().contains(lowerCaseFilter) ||
                        client.getCode().toLowerCase().contains(lowerCaseFilter) ||
                        (client.getCity() != null && client.getCity().toLowerCase().contains(lowerCaseFilter));
            });
        });

        SortedList<ClientDTO> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(clientTable.comparatorProperty());
        clientTable.setItems(sortedData);
    }

    private void setupSelectionListener() {
        clientTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selection) -> {
            boolean hasSelection = (selection != null);
            editButton.setDisable(!hasSelection);
            deleteButton.setDisable(!hasSelection);
        });
    }

    private void applyRoleRestrictions() {
        boolean canModify = SessionManager.isAdmin() || SessionManager.isCommercial();

        addButton.setDisable(!canModify);
        editButton.setDisable(true);
        deleteButton.setDisable(true);

        if (!canModify) {
            if (SessionManager.isSpf()) {
                clientTable.setPlaceholder(new Label("📤 SPF\nAccès clients en consultation"));
            } else if (SessionManager.isComptabilite()) {
                clientTable.setPlaceholder(new Label("💰 Comptabilité\nAccès clients en consultation"));
            }
        }
    }

    private void loadClients() {
        masterData.setAll(clientService.getAllActiveClients());
    }

    @FXML
    private void handleAdd() {
        if (!SessionManager.canManageClients()) {
            AlertUtil.showWarning("Accès refusé",
                    "Vous n'avez pas les droits pour ajouter un client.\n" +
                            "Seul l'administrateur peut gérer les clients.");
            return;
        }
        showClientForm(null);
    }

    @FXML
    private void handleEdit() {
        if (!SessionManager.canManageClients()) {
            AlertUtil.showWarning("Accès refusé",
                    "Vous n'avez pas les droits pour modifier un client.\n" +
                            "Seul l'administrateur peut gérer les clients.");
            return;
        }
        ClientDTO selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            showClientForm(selected);
        }
    }

    @FXML
    private void handleDelete() {
        if (!SessionManager.canManageClients()) {
            AlertUtil.showWarning("Accès refusé",
                    "Vous n'avez pas les droits pour supprimer un client.\n" +
                            "Seul l'administrateur peut gérer les clients.");
            return;
        }
        ClientDTO selected = clientTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        boolean confirm = AlertUtil.showConfirmation("Confirmation",
                "Voulez-vous vraiment supprimer le client " + selected.getName() + " ?\n\nCette action est irréversible.");

        if (confirm) {
            boolean deleted = clientService.deleteClient(selected.getId());
            if (deleted) {
                loadClients();
                AlertUtil.showInfo("Succès", "Client supprimé avec succès");
            } else {
                AlertUtil.showError("Erreur", "Impossible de supprimer le client");
            }
        }
    }

    private void showClientForm(ClientDTO client) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/client_form.fxml"));
            Parent root = loader.load();

            ClientFormController controller = loader.getController();
            controller.setClient(client);
            controller.setClientService(clientService);

            Stage stage = new Stage();
            stage.setTitle(client == null ? "Nouveau client" : "Modifier client");
            stage.setScene(new Scene(root, 650, 550));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(clientTable.getScene().getWindow());
            stage.showAndWait();

            loadClients();

        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le formulaire");
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) clientTable.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleRefresh() {
        loadClients();
        searchField.clear();
        AlertUtil.showInfo("Actualisation", "La liste des clients a été actualisée");
    }

    public void setReadOnly(boolean readOnly) {
        System.out.println("🔧 [ClientController] setReadOnly appelé avec: " + readOnly);
        if (readOnly) {
            if (addButton != null) addButton.setDisable(true);
            if (editButton != null) editButton.setDisable(true);
            if (deleteButton != null) deleteButton.setDisable(true);
        } else {
            if (addButton != null) addButton.setDisable(!SessionManager.isAdmin());
            if (editButton != null) editButton.setDisable(true);
            if (deleteButton != null) deleteButton.setDisable(true);
        }
    }
}