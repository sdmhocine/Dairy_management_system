package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.application.service.supplychain.reception.GoodsReceptionService;
import com.giplait.inventory.domain.model.GoodsReception;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public class GoodsReceptionController {

    @FXML private TableView<GoodsReception> receptionTable;
    @FXML private TableColumn<GoodsReception, String> colReceptionNumber;
    @FXML private TableColumn<GoodsReception, String> colDate;
    @FXML private TableColumn<GoodsReception, String> colType;
    @FXML private TableColumn<GoodsReception, String> colSupplier;
    @FXML private TableColumn<GoodsReception, String> colStatus;
    @FXML private TableColumn<GoodsReception, String> colReceivedBy;

    @FXML private Button newReceptionButton;
    @FXML private Button viewButton;
    @FXML private Button refreshButton;

    @FXML private Label totalPendingLabel;
    @FXML private Label totalAcceptedLabel;

    private final GoodsReceptionService receptionService = new GoodsReceptionService();
    private final ObservableList<GoodsReception> receptionList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSelectionListener();
        applyRoleRestrictions();
        loadReceptions();
        updateStats();
    }

    private void setupTableColumns() {
        colReceptionNumber.setCellValueFactory(new PropertyValueFactory<>("receptionNumber"));
        colDate.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getReceptionDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                ));
        colType.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getReceptionType().getLabel()
                ));
        colSupplier.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusLabel"));
        colReceivedBy.setCellValueFactory(new PropertyValueFactory<>("receivedByName"));

        // Style for status column
        colStatus.setCellFactory(tc -> new TableCell<GoodsReception, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    GoodsReception reception = getTableView().getItems().get(getIndex());
                    setStyle(reception.getStatusStyle());
                }
            }
        });
    }

    private void setupSelectionListener() {
        receptionTable.getSelectionModel().selectedItemProperty().addListener((obs, old, selection) -> {
            viewButton.setDisable(selection == null);
        });
    }

    private void applyRoleRestrictions() {
        boolean canReceive = SessionManager.canReceiveStock() || SessionManager.isAdmin();
        newReceptionButton.setDisable(!canReceive);
        viewButton.setDisable(true);
    }

    private void loadReceptions() {
        receptionList.setAll(receptionService.getAllReceptions());
        receptionTable.setItems(receptionList);
    }

    private void updateStats() {
        long pending = receptionList.stream()
                .filter(r -> r.getStatus() == GoodsReception.Status.EN_ATTENTE ||
                        r.getStatus() == GoodsReception.Status.EN_COURS_VALIDATION)
                .count();
        long accepted = receptionList.stream()
                .filter(r -> r.getStatus() == GoodsReception.Status.ACCEPTE ||
                        r.getStatus() == GoodsReception.Status.ACCEPTE_PARTIEL)
                .count();

        totalPendingLabel.setText("📋 En attente: " + pending);
        totalAcceptedLabel.setText("✅ Acceptées: " + accepted);
    }

    // In GoodsReceptionController.java - Update handleNewReception method

    @FXML
    private void handleNewReception() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/goods_reception_form.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Nouvelle Réception de Marchandises");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(receptionTable.getScene().getWindow());
            stage.showAndWait();

            loadReceptions();
            updateStats();

        } catch (IOException e) {
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le formulaire: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleView() {
        GoodsReception selected = receptionTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/supplychain/goods_reception_detail.fxml"));
            Parent root = loader.load();

            GoodsReceptionDetailController controller = loader.getController();
            controller.setReception(selected);

            Stage stage = new Stage();
            stage.setTitle("Détail Réception - " + selected.getReceptionNumber());
            stage.setScene(new Scene(root, 700, 500));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(receptionTable.getScene().getWindow());
            stage.show();

        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le détail: " + e.getMessage());
        }
    }

    private boolean readOnly = false;

    public void setReadOnly(boolean readOnly) {
        this.readOnly = readOnly;
        newReceptionButton.setDisable(readOnly);
        // View button always enabled for consultation
    }

    @FXML
    private void handleRefresh() {
        loadReceptions();
        updateStats();
    }

    @FXML
    private void handleClose() {
        ((Stage) receptionTable.getScene().getWindow()).close();
    }
}