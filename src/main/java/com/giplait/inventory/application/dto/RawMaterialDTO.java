package com.giplait.inventory.application.dto;

import com.giplait.inventory.domain.model.RawMaterial;
import com.giplait.inventory.domain.valueobject.Money;
import com.giplait.inventory.domain.valueobject.Quantity;
import com.giplait.inventory.domain.valueobject.SKU;

import java.math.BigDecimal;
import java.time.LocalDate;

public class RawMaterialDTO {

    private Long id;
    private String sku;
    private String name;
    private String description;
    private String category;
    private String categoryLabel;
    private BigDecimal currentStock;
    private String unit;
    private BigDecimal minStock;
    private BigDecimal maxStock;
    private BigDecimal unitPurchasePrice;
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
    private boolean lowStock;
    private boolean outOfStock;

    public RawMaterialDTO() {}

    public RawMaterialDTO(RawMaterial material) {
        this.id = material.getId();
        this.sku = material.getSku().getValue();
        this.name = material.getName();
        this.description = material.getDescription();
        this.category = material.getCategory().name();
        this.categoryLabel = material.getCategory().getLabel();
        this.currentStock = material.getCurrentStock().getValue();
        this.unit = material.getCurrentStock().getUnit().getCode();
        this.minStock = material.getMinStock().getValue();
        this.maxStock = material.getMaxStock() != null ? material.getMaxStock().getValue() : null;
        this.unitPurchasePrice = material.getUnitPurchasePrice() != null ?
                material.getUnitPurchasePrice().getAmount() : null;
        this.defaultSupplierId = material.getDefaultSupplierId();
        this.defaultSupplierName = material.getDefaultSupplierName();
        this.leadTimeDays = material.getLeadTimeDays();
        this.storageLocation = material.getStorageLocation();
        this.storageConditions = material.getStorageConditions();
        this.requiresLabAnalysis = material.isRequiresLabAnalysis();
        this.perishable = material.isPerishable();
        this.currentBatchNumber = material.getCurrentBatchNumber();
        this.currentBatchExpiry = material.getCurrentBatchExpiry();
        this.active = material.isActive();
        this.lowStock = material.isLowStock();
        this.outOfStock = material.isOutOfStock();
    }

    public RawMaterial toRawMaterial() {
        SKU skuObj = new SKU(this.sku);
        RawMaterial.RawMaterialCategory cat = RawMaterial.RawMaterialCategory.valueOf(this.category);
        Quantity.Unit unitObj = mapUnit(this.unit);
        Quantity initialStock = new Quantity(this.currentStock != null ? this.currentStock : BigDecimal.ZERO, unitObj);

        RawMaterial material = new RawMaterial(skuObj, this.name, cat, initialStock);
        material.setId(this.id);
        material.setDescription(this.description);
        material.setMinStock(new Quantity(this.minStock, unitObj));

        if (this.maxStock != null) {
            material.setMaxStock(new Quantity(this.maxStock, unitObj));
        }

        if (this.unitPurchasePrice != null) {
            material.setUnitPurchasePrice(Money.DZD(this.unitPurchasePrice));
        }

        material.setDefaultSupplierId(this.defaultSupplierId);
        material.setDefaultSupplierName(this.defaultSupplierName);
        material.setLeadTimeDays(this.leadTimeDays);
        material.setStorageLocation(this.storageLocation);
        material.setStorageConditions(this.storageConditions);
        material.setRequiresLabAnalysis(this.requiresLabAnalysis);
        material.setPerishable(this.perishable);
        material.setCurrentBatchNumber(this.currentBatchNumber);
        material.setCurrentBatchExpiry(this.currentBatchExpiry);
        material.setActive(this.active);

        return material;
    }

    private Quantity.Unit mapUnit(String unitCode) {
        return switch (unitCode) {
            case "L" -> Quantity.Unit.LITER;
            case "KG" -> Quantity.Unit.KILOGRAM;
            case "PC", "UNITE" -> Quantity.Unit.PIECE;
            default -> Quantity.Unit.UNIT;
        };
    }

    public String getStockStatus() {
        if (Boolean.TRUE.equals(outOfStock)) return "RUPTURE";
        if (Boolean.TRUE.equals(lowStock)) return "STOCK BAS";
        return "NORMAL";
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getCategoryLabel() { return categoryLabel; }
    public void setCategoryLabel(String categoryLabel) { this.categoryLabel = categoryLabel; }

    public BigDecimal getCurrentStock() { return currentStock; }
    public void setCurrentStock(BigDecimal currentStock) { this.currentStock = currentStock; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public BigDecimal getMinStock() { return minStock; }
    public void setMinStock(BigDecimal minStock) { this.minStock = minStock; }

    public BigDecimal getMaxStock() { return maxStock; }
    public void setMaxStock(BigDecimal maxStock) { this.maxStock = maxStock; }

    public BigDecimal getUnitPurchasePrice() { return unitPurchasePrice; }
    public void setUnitPurchasePrice(BigDecimal unitPurchasePrice) { this.unitPurchasePrice = unitPurchasePrice; }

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

    public boolean isLowStock() { return lowStock; }
    public void setLowStock(boolean lowStock) { this.lowStock = lowStock; }

    public boolean isOutOfStock() { return outOfStock; }
    public void setOutOfStock(boolean outOfStock) { this.outOfStock = outOfStock; }
}