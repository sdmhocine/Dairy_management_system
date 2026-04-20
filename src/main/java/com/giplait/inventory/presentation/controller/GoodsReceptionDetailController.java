package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.domain.model.GoodsReception;
import com.giplait.inventory.domain.model.GoodsReceptionLine;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

public class GoodsReceptionDetailController {

    @FXML private Label receptionNumberLabel;
    @FXML private Label receptionDateLabel;
    @FXML private Label supplierLabel;
    @FXML private Label receptionTypeLabel;
    @FXML private Label statusLabel;
    @FXML private Label deliveryNoteLabel;
    @FXML private Label invoiceLabel;
    @FXML private Label vehicleLabel;
    @FXML private Label driverLabel;
    @FXML private Label receivedByLabel;
    @FXML private Label notesLabel;

    @FXML private TableView<GoodsReceptionLine> linesTable;
    @FXML private TableColumn<GoodsReceptionLine, String> colSku;
    @FXML private TableColumn<GoodsReceptionLine, String> colName;
    @FXML private TableColumn<GoodsReceptionLine, BigDecimal> colQuantity;
    @FXML private TableColumn<GoodsReceptionLine, String> colUnit;
    @FXML private TableColumn<GoodsReceptionLine, String> colBatch;
    @FXML private TableColumn<GoodsReceptionLine, String> colCondition;
    @FXML private TableColumn<GoodsReceptionLine, String> colStatus;

    @FXML
    public void initialize() {
        setupTableColumns();
    }

    private void setupTableColumns() {
        colSku.setCellValueFactory(new PropertyValueFactory<>("productSku"));
        colName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantityReceived"));
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colBatch.setCellValueFactory(new PropertyValueFactory<>("batchNumber"));
        colCondition.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getConditionLabel()));
        colStatus.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatusLabel()));
    }

    public void setReception(GoodsReception reception) {
        receptionNumberLabel.setText(reception.getReceptionNumber());
        receptionDateLabel.setText(reception.getReceptionDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        supplierLabel.setText(reception.getSupplierName());
        receptionTypeLabel.setText(reception.getReceptionType().getLabel());
        statusLabel.setText(reception.getStatusLabel());
        deliveryNoteLabel.setText(reception.getDeliveryNoteNumber() != null ? reception.getDeliveryNoteNumber() : "-");
        invoiceLabel.setText(reception.getInvoiceNumber() != null ? reception.getInvoiceNumber() : "-");
        vehicleLabel.setText(reception.getVehiclePlate() != null ? reception.getVehiclePlate() : "-");
        driverLabel.setText(reception.getDriverName() != null ? reception.getDriverName() : "-");
        receivedByLabel.setText(reception.getReceivedByName() != null ? reception.getReceivedByName() : "-");
        notesLabel.setText(reception.getNotes() != null ? reception.getNotes() : "-");

        linesTable.setItems(FXCollections.observableArrayList(reception.getLines()));
    }

    @FXML
    private void handleClose() {
        ((Stage) receptionNumberLabel.getScene().getWindow()).close();
    }
}