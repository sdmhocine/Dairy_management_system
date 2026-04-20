package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class ProductionLinesController {

    @FXML private TableView<ProductionLineVO> linesTable;
    @FXML private TableColumn<ProductionLineVO, String> colCode;
    @FXML private TableColumn<ProductionLineVO, String> colName;
    @FXML private TableColumn<ProductionLineVO, String> colType;
    @FXML private TableColumn<ProductionLineVO, String> colStatus;

    @FXML private Button createSupplyRequestButton;
    @FXML private Button declareProductionButton;
    @FXML private Button viewRequestsButton;
    @FXML private Label infoLabel;

    private final ObservableList<ProductionLineVO> linesList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        setupSelectionListener();
        checkPermissions();
        loadProductionLines();
    }

    private void setupTableColumns() {
        colCode.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCode()));
        colName.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));
        colType.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getType()));
        colStatus.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getStatus()));
        linesTable.setItems(linesList);
    }

    private void setupSelectionListener() {
        linesTable.getSelectionModel().selectedItemProperty().addListener((obs, old, sel) -> {
            boolean hasSelection = sel != null;
            createSupplyRequestButton.setDisable(!hasSelection);
            declareProductionButton.setDisable(!hasSelection);
        });
    }

    private void checkPermissions() {
        boolean canManage = SessionManager.isProduction() || SessionManager.isAdmin();
        createSupplyRequestButton.setDisable(true);
        declareProductionButton.setDisable(true);

        if (canManage) {
            infoLabel.setText("🏭 Sélectionnez une ligne pour créer une demande ou déclarer la production");
            infoLabel.setStyle("-fx-text-fill: #27ae60;");
        } else {
            infoLabel.setText("👁️ Mode consultation");
            infoLabel.setStyle("-fx-text-fill: #e67e22;");
        }
    }

    private void loadProductionLines() {
        linesList.clear();
        linesList.add(new ProductionLineVO("LIGNE-01", "Ligne Lait et Lben", "Lait/Lben", "🟢 Active"));
        linesList.add(new ProductionLineVO("LIGNE-02", "Ligne Yaourt", "Yaourt", "🟢 Active"));
        linesList.add(new ProductionLineVO("LIGNE-03", "Ligne Crème et Beurre", "Crème/Beurre", "🟢 Active"));
        linesList.add(new ProductionLineVO("LIGNE-04", "Ligne Fromage", "Fromage", "🟢 Active"));
        linesTable.getSelectionModel().selectFirst();
    }

    @FXML
    private void handleCreateSupplyRequest() {
        ProductionLineVO selected = linesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner une ligne de production");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/supply_request_form.fxml"));
            Parent root = loader.load();

            SupplyRequestFormController controller = loader.getController();
            controller.setProductionLine(selected.getCode(), selected.getName());

            Stage stage = new Stage();
            stage.setTitle("Nouvelle Demande d'Approvisionnement - " + selected.getName());
            stage.setScene(new Scene(root, 800, 700));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(linesTable.getScene().getWindow());
            stage.showAndWait();

        } catch (IOException e) {
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le formulaire");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeclareProduction() {
        ProductionLineVO selected = linesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertUtil.showWarning("Sélection requise", "Veuillez sélectionner une ligne de production");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/production_declaration_form.fxml"));
            Parent root = loader.load();

            ProductionDeclarationController controller = loader.getController();
            controller.setProductionLine(selected.getCode(), selected.getName(), selected.getType());

            Stage stage = new Stage();
            stage.setTitle("Déclaration de Production - " + selected.getName());
            stage.setScene(new Scene(root, 800, 700));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(linesTable.getScene().getWindow());
            stage.showAndWait();

        } catch (IOException e) {
            AlertUtil.showError("Erreur", "Impossible d'ouvrir le formulaire");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleViewRequests() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/giplait/fxml/supply_request_list.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Demandes d'Approvisionnement");
            stage.setScene(new Scene(root, 900, 600));
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(linesTable.getScene().getWindow());
            stage.show();

        } catch (IOException e) {
            AlertUtil.showError("Erreur", "Impossible d'ouvrir la liste");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRefresh() {
        loadProductionLines();
    }

    @FXML
    private void handleClose() {
        ((Stage) linesTable.getScene().getWindow()).close();
    }

    public static class ProductionLineVO {
        private final String code;
        private final String name;
        private final String type;
        private final String status;

        public ProductionLineVO(String code, String name, String type, String status) {
            this.code = code;
            this.name = name;
            this.type = type;
            this.status = status;
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public String getType() { return type; }
        public String getStatus() { return status; }
    }
}