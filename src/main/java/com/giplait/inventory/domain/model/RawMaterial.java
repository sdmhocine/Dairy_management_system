package com.giplait.inventory.domain.model;

import com.giplait.inventory.domain.valueobject.Money;
import com.giplait.inventory.domain.valueobject.Quantity;
import com.giplait.inventory.domain.valueobject.SKU;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public class RawMaterial {

    public enum RawMaterialCategory {
        LAIT_CRU("Lait cru", true, true),
        POUDRE_LAIT("Poudre de lait", false, true),
        INGREDIENT("Ingrédient", false, true),
        EMBALLAGE("Emballage", false, false),
        PRODUIT_CHIMIQUE("Produit chimique", false, false),
        PIECE_RECHANGE("Pièce de rechange", false, false),
        AUTRE("Autre", false, false);

        private final String label;
        private final boolean requiresLabAnalysis;
        private final boolean perishable;

        RawMaterialCategory(String label, boolean requiresLabAnalysis, boolean perishable) {
            this.label = label;
            this.requiresLabAnalysis = requiresLabAnalysis;
            this.perishable = perishable;
        }

        public String getLabel() { return label; }
        public boolean requiresLabAnalysis() { return requiresLabAnalysis; }
        public boolean isPerishable() { return perishable; }
    }

    private Long id;
    private SKU sku;
    private String name;
    private String description;
    private RawMaterialCategory category;
    private Quantity currentStock;
    private Quantity minStock;
    private Quantity maxStock;
    private Money unitPurchasePrice;
    private Long defaultSupplierId;
    private String defaultSupplierName;
    private Integer leadTimeDays;
    private String storageLocation;
    private String storageConditions;
    private boolean requiresLabAnalysis;
    private boolean perishable;
    private String currentBatchNumber;
    private LocalDate currentBatchExpiry;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RawMaterial() {
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public RawMaterial(SKU sku, String name, RawMaterialCategory category, Quantity initialStock) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.currentStock = initialStock;
        this.minStock = new Quantity(BigDecimal.ZERO, initialStock.getUnit());
        this.maxStock = new Quantity(BigDecimal.ZERO, initialStock.getUnit());
        this.requiresLabAnalysis = category.requiresLabAnalysis();
        this.perishable = category.isPerishable();
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }

    public void receiveStock(Quantity quantity) {
        if (!this.currentStock.getUnit().equals(quantity.getUnit())) {
            throw new IllegalArgumentException("Unités incompatibles");
        }
        this.currentStock = this.currentStock.add(quantity);
        this.updatedAt = LocalDateTime.now();
    }

    public void issueStock(Quantity quantity) {
        if (!this.currentStock.getUnit().equals(quantity.getUnit())) {
            throw new IllegalArgumentException("Unités incompatibles");
        }
        if (this.currentStock.getValue().compareTo(quantity.getValue()) < 0) {
            throw new IllegalStateException("Stock insuffisant pour " + this.sku);
        }
        this.currentStock = this.currentStock.subtract(quantity);
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isLowStock() {
        if (minStock == null || minStock.getValue() == null) return false;
        return this.currentStock.getValue().compareTo(this.minStock.getValue()) <= 0;
    }

    public boolean isOutOfStock() {
        return this.currentStock.getValue().compareTo(BigDecimal.ZERO) == 0;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public SKU getSku() { return sku; }
    public void setSku(SKU sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public RawMaterialCategory getCategory() { return category; }
    public void setCategory(RawMaterialCategory category) {
        this.category = category;
        this.requiresLabAnalysis = category.requiresLabAnalysis();
        this.perishable = category.isPerishable();
    }

    public Quantity getCurrentStock() { return currentStock; }
    public void setCurrentStock(Quantity currentStock) { this.currentStock = currentStock; }

    public Quantity getMinStock() { return minStock; }
    public void setMinStock(Quantity minStock) { this.minStock = minStock; }

    public Quantity getMaxStock() { return maxStock; }
    public void setMaxStock(Quantity maxStock) { this.maxStock = maxStock; }

    public Money getUnitPurchasePrice() { return unitPurchasePrice; }
    public void setUnitPurchasePrice(Money unitPurchasePrice) { this.unitPurchasePrice = unitPurchasePrice; }

    public Long getDefaultSupplierId() { return defaultSupplierId; }
    public void setDefaultSupplierId(Long defaultSupplierId) { this.defaultSupplierId = defaultSupplierId; }

    public String getDefaultSupplierName() { return defaultSupplierName; }
    public void setDefaultSupplierName(String defaultSupplierName) { this.defaultSupplierName = defaultSupplierName; }

    public Integer getLeadTimeDays() { return leadTimeDays; }
    public void setLeadTimeDays(Integer leadTimeDays) { this.leadTimeDays = leadTimeDays; }

    public String getStorageLocation() { return storageLocation; }
    public void setStorageLocation(String storageLocation) { this.storageLocation = storageLocation; }

    public String getStorageConditions() { return storageConditions; }
    public void setStorageConditions(String storageConditions) { this.storageConditions = storageConditions; }

    public boolean isRequiresLabAnalysis() { return requiresLabAnalysis; }
    public void setRequiresLabAnalysis(boolean requiresLabAnalysis) { this.requiresLabAnalysis = requiresLabAnalysis; }

    public boolean isPerishable() { return perishable; }
    public void setPerishable(boolean perishable) { this.perishable = perishable; }

    public String getCurrentBatchNumber() { return currentBatchNumber; }
    public void setCurrentBatchNumber(String currentBatchNumber) { this.currentBatchNumber = currentBatchNumber; }

    public LocalDate getCurrentBatchExpiry() { return currentBatchExpiry; }
    public void setCurrentBatchExpiry(LocalDate currentBatchExpiry) { this.currentBatchExpiry = currentBatchExpiry; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public boolean isNearExpiry() {
        if (currentBatchExpiry == null) return false;
        return LocalDate.now().plusDays(7).isAfter(currentBatchExpiry);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RawMaterial that = (RawMaterial) o;
        return Objects.equals(sku, that.sku);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sku);
    }

    @Override
    public String toString() {
        return sku + " - " + name + " (" + currentStock + ")";
    }
}