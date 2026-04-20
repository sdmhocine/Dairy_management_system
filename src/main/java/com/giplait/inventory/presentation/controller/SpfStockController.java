package com.giplait.inventory.presentation.controller;

import com.giplait.inventory.application.service.SessionManager;
import com.giplait.inventory.presentation.util.AlertUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SpfStockController {

    @FXML private TableView<FinishedProductVO> productTable;
    @FXML private TableColumn<FinishedProductVO, String> colSku;
    @FXML private TableColumn<FinishedProductVO, String> colName;
    @FXML private TableColumn<FinishedProductVO, String> colCategory;
    @FXML private TableColumn<FinishedProductVO, BigDecimal> colStock;
    @FXML private TableColumn<FinishedProductVO, String> colUnit;
    @FXML private TableColumn<FinishedProductVO, BigDecimal> colSellingPrice;
    @FXML private TableColumn<FinishedProductVO, String> colStatus;
    @FXML private TableColumn<FinishedProductVO, LocalDate> colExpiry;

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;

    @FXML private Label totalLabel;
    @FXML private Label lowStockLabel;
    @FXML private Label outOfStockLabel;
    @FXML private Label valueLabel;
    @FXML private Label userLabel;

    private final ObservableList<FinishedProductVO> productList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTableColumns();
        setupFilters();
        loadProducts();
        updateStats();
        showUserInfo();
    }

    private void setupTableColumns() {
        colSku.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSku()));
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        colCategory.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCategory()));
        colStock.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getStock()));
        colUnit.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUnit()));
        colSellingPrice.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getSellingPrice()));
        colStatus.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));
        colExpiry.setCellValueFactory(data -> new javafx.beans.property.SimpleObjectProperty<>(data.getValue().getExpiryDate()));

        colStock.setCellFactory(tc -> new TableCell<FinishedProductVO, BigDecimal>() {
            @Override
            protected void updateItem(BigDecimal stock, boolean empty) {
                super.updateItem(stock, empty);
                if (empty || stock == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(stock.toString());
                    FinishedProductVO item = getTableView().getItems().get(getIndex());
                    if (stock.compareTo(BigDecimal.ZERO) == 0) {
                        setStyle("-fx-background-color: #fdedec; -fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    } else if (stock.compareTo(item.getMinStock()) <= 0) {
                        setStyle("-fx-background-color: #fef9e7; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    }
                }
            }
        });

        productTable.setItems(productList);
    }

    private void setupFilters() {
        categoryFilter.getItems().addAll("Tous", "Lait pasteurisé", "Lben", "Yaourt", "Crème", "Beurre", "Fromage");
        categoryFilter.setValue("Tous");
        searchField.textProperty().addListener((obs, old, val) -> filterProducts());
        categoryFilter.setOnAction(e -> filterProducts());
    }

    private void filterProducts() {
        String search = searchField.getText().toLowerCase();
        String category = categoryFilter.getValue();

        ObservableList<FinishedProductVO> filtered = FXCollections.observableArrayList();
        for (FinishedProductVO p : allProducts) {
            boolean matchesSearch = search.isEmpty() ||
                    p.getName().toLowerCase().contains(search) ||
                    p.getSku().toLowerCase().contains(search);
            boolean matchesCategory = "Tous".equals(category) || p.getCategory().equals(category);
            if (matchesSearch && matchesCategory) {
                filtered.add(p);
            }
        }
        productTable.setItems(filtered);
        updateStats();
    }

    private final ObservableList<FinishedProductVO> allProducts = FXCollections.observableArrayList();

    private void loadProducts() {
        allProducts.clear();
        allProducts.add(new FinishedProductVO("PF-LAIT-1L", "Lait Pasteurisé 1L", "Lait pasteurisé",
                new BigDecimal("5000"), "PC", new BigDecimal("75.00"), new BigDecimal("1000"), LocalDate.now().plusDays(5)));
        allProducts.add(new FinishedProductVO("PF-LBEN-1L", "Lben 1L", "Lben",
                new BigDecimal("3000"), "PC", new BigDecimal("65.00"), new BigDecimal("500"), LocalDate.now().plusDays(4)));
        allProducts.add(new FinishedProductVO("PF-YAOURT-NAT", "Yaourt Nature 100g", "Yaourt",
                new BigDecimal("10000"), "PC", new BigDecimal("25.00"), new BigDecimal("2000"), LocalDate.now().plusDays(25)));
        allProducts.add(new FinishedProductVO("PF-YAOURT-VAN", "Yaourt Vanille 100g", "Yaourt",
                new BigDecimal("500"), "PC", new BigDecimal("28.00"), new BigDecimal("1500"), LocalDate.now().plusDays(28)));
        allProducts.add(new FinishedProductVO("PF-CREME-50CL", "Crème Fraîche 50cl", "Crème",
                new BigDecimal("1500"), "PC", new BigDecimal("120.00"), new BigDecimal("300"), LocalDate.now().plusDays(18)));
        allProducts.add(new FinishedProductVO("PF-BEURRE-250G", "Beurre Doux 250g", "Beurre",
                new BigDecimal("2000"), "PC", new BigDecimal("180.00"), new BigDecimal("400"), LocalDate.now().plusDays(55)));

        filterProducts();
    }

    private void updateStats() {
        ObservableList<FinishedProductVO> items = productTable.getItems();
        totalLabel.setText(String.valueOf(items.size()));

        long lowStock = items.stream().filter(p -> p.getStock().compareTo(p.getMinStock()) <= 0 && p.getStock().compareTo(BigDecimal.ZERO) > 0).count();
        long outOfStock = items.stream().filter(p -> p.getStock().compareTo(BigDecimal.ZERO) == 0).count();

        lowStockLabel.setText(String.valueOf(lowStock));
        outOfStockLabel.setText(String.valueOf(outOfStock));

        BigDecimal totalValue = items.stream()
                .map(p -> p.getStock().multiply(p.getSellingPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        valueLabel.setText(String.format("%,.0f DA", totalValue));
    }

    private void showUserInfo() {
        userLabel.setText("👤 " + SessionManager.getCurrentUserFullName() + " (SPF)");
    }

    @FXML
    private void handleRefresh() {
        loadProducts();
        searchField.clear();
        categoryFilter.setValue("Tous");
    }

    @FXML
    private void handleClose() {
        ((Stage) productTable.getScene().getWindow()).close();
    }

    public static class FinishedProductVO {
        private final String sku, name, category, unit;
        private final BigDecimal stock, sellingPrice, minStock;
        private final LocalDate expiryDate;

        public FinishedProductVO(String sku, String name, String category, BigDecimal stock,
                                 String unit, BigDecimal sellingPrice, BigDecimal minStock, LocalDate expiryDate) {
            this.sku = sku; this.name = name; this.category = category;
            this.stock = stock; this.unit = unit; this.sellingPrice = sellingPrice;
            this.minStock = minStock; this.expiryDate = expiryDate;
        }

        public String getSku() { return sku; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public BigDecimal getStock() { return stock; }
        public String getUnit() { return unit; }
        public BigDecimal getSellingPrice() { return sellingPrice; }
        public BigDecimal getMinStock() { return minStock; }
        public LocalDate getExpiryDate() { return expiryDate; }

        public String getStatus() {
            if (stock.compareTo(BigDecimal.ZERO) == 0) return "RUPTURE";
            if (stock.compareTo(minStock) <= 0) return "STOCK BAS";
            return "NORMAL";
        }
    }
}