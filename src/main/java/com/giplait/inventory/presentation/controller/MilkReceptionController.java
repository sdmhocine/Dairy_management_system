package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.application.service.supplychain.reception.MilkReceptionService;
import com.giplait.inventory.domain.model.MilkReception;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MilkReceptionController {

    @FXML private TableView<MilkReception> receptionTable;
    @FXML private TableColumn<MilkReception, String> colReceptionNumber;
    @FXML private TableColumn<MilkReception, String> colDate;
    @FXML private TableColumn<MilkReception, String> colSupplier;
    @FXML private TableColumn<MilkReception, BigDecimal> colVolume;
    @FXML private TableColumn<MilkReception, String> colStatus;
    @FXML private TableColumn<MilkReception, String> colReceivedBy;

    @FXML private Button newReceptionButton;
    @FXML private Button refreshButton;

    @FXML private Label pendingCountLabel;
    @FXML private Label totalVolumeLabel;

    private final MilkReceptionService receptionService = new MilkReceptionService();
    private final ObservableList<MilkReception> receptionList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        applyRoleRestrictions();
        loadReceptions();
        updateStats();
    }

    private void setupTableColumns() {
        colReceptionNumber.setCellValueFactory(new PropertyValueFactory<>("receptionNumber"));
        colDate.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getReceptionDate();
            return date != null ?
                    new javafx.beans.property.SimpleStringProperty(
                            date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))) :
                    new javafx.beans.property.SimpleStringProperty("");
        });
        colSupplier.setCellValueFactory(new PropertyValueFactory<>("supplierName"));
        colVolume.setCellValueFactory(new PropertyValueFactory<>("measuredVolume"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("statusLabel"));
        colReceivedBy.setCellValueFactory(new PropertyValueFactory<>("receivedByName"));

        colStatus.setCellFactory(tc -> new TableCell<MilkReception, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    MilkReception reception = getTableView().getItems().get(getIndex());
                    setStyle(reception.getStatusStyle());
                }
            }
        });
    }

    private void applyRoleRestrictions() {
        boolean canReceive = SessionManager.canReceiveStock();
        newReceptionButton.setDisable(!canReceive);
    }

    private void loadReceptions() {
        receptionList.setAll(receptionService.getAllReceptions());
        receptionTable.setItems(receptionList);
    }

    private void updateStats() {
        long pending = receptionList.stream()
                .filter(r -> r.getStatus() == MilkReception.Status.EN_ATTENTE ||
                        r.getStatus() == MilkReception.Status.ECHANTILLONNE)
                .count();
        pendingCountLabel.setText("En attente Labo: " + pending);

        BigDecimal total = receptionList.stream()
                .filter(r -> r.getStatus() == MilkReception.Status.ACCEPTE)
                .map(MilkReception::getMeasuredVolume)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        totalVolumeLabel.setText(String.format("Total accepté: %.0f L", total));
    }

    @FXML
    private void handleNewReception() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/milk_reception_form.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Nouvelle Réception de Lait");
            stage.setScene(new Scene(root, 600, 500));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(receptionTable.getScene().getWindow());
            stage.showAndWait();

            loadReceptions();
            updateStats();

        } catch (Exception e) {
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le formulaire: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        loadReceptions();
        updateStats();
        AlertUtil.showInfo("Actualisation", "Liste des réceptions actualisée");
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) receptionTable.getScene().getWindow();
        stage.close();
    }
}