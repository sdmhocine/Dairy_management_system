package com.giplait.inventory.domain.model;

import com.giplait.inventory.domain.valueobject.Money;
import com.giplait.inventory.domain.valueobject.Quantity;
import com.giplait.inventory.domain.valueobject.SKU;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class FinishedProduct {

    public enum FinishedProductCategory {
        LAIT_PASTEURISE("Lait pasteurisé", 7),
        LAIT_UHT("Lait UHT", 90),
        LBEN("Lben", 7),
        YAOURT_NATURE("Yaourt nature", 30),
        YAOURT_AROMATISE("Yaourt aromatisé", 30),
        CREME_FRAICHE("Crème fraîche", 21),
        BEURRE("Beurre", 60),
        FROMAGE_FRAIS("Fromage frais", 21),
        FROMAGE_AFFINE("Fromage affiné", 60),
        AUTRE("Autre", 30);

        private final String label;
        private final int defaultShelfLifeDays;

        FinishedProductCategory(String label, int defaultShelfLifeDays) {
            this.label = label;
            this.defaultShelfLifeDays = defaultShelfLifeDays;
        }

        public String getLabel() { return label; }
        public int getDefaultShelfLifeDays() { return defaultShelfLifeDays; }
    }

    private Long id;
    private SKU sku;
    private String name;
    private String description;
    private FinishedProductCategory category;
    private Quantity currentStock;
    private Quantity minStock;
    private Quantity maxStock;
    private Money unitProductionCost;
    private Money unitSellingPrice;
    private BigDecimal tvaRate;
    private String packagingType;
    private String packagingSize;
    private Integer unitsPerPack;
    private Integer shelfLifeDays;
    private String storageTemperature;
    private Long productionLineId;
    private String productionLineName;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public FinishedProduct() {
        this.active = true;
        this.tvaRate = new BigDecimal("19.00");
        this.createdAt = LocalDateTime.now();
    }

    public FinishedProduct(SKU sku, String name, FinishedProductCategory category, Quantity initialStock) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.currentStock = initialStock;
        this.minStock = new Quantity(BigDecimal.ZERO, initialStock.getUnit());
        this.maxStock = new Quantity(BigDecimal.ZERO, initialStock.getUnit());
        this.shelfLifeDays = category.getDefaultShelfLifeDays();
        this.tvaRate = new BigDecimal("19.00");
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

    public Money getPriceTTC() {
        if (unitSellingPrice == null) return Money.zero();
        return unitSellingPrice.multiply(BigDecimal.ONE.add(tvaRate.divide(new BigDecimal("100"))));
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

    public FinishedProductCategory getCategory() { return category; }
    public void setCategory(FinishedProductCategory category) {
        this.category = category;
        this.shelfLifeDays = category.getDefaultShelfLifeDays();
    }

    public Quantity getCurrentStock() { return currentStock; }
    public void setCurrentStock(Quantity currentStock) { this.currentStock = currentStock; }

    public Quantity getMinStock() { return minStock; }
    public void setMinStock(Quantity minStock) { this.minStock = minStock; }

    public Quantity getMaxStock() { return maxStock; }
    public void setMaxStock(Quantity maxStock) { this.maxStock = maxStock; }

    public Money getUnitProductionCost() { return unitProductionCost; }
    public void setUnitProductionCost(Money unitProductionCost) { this.unitProductionCost = unitProductionCost; }

    public Money getUnitSellingPrice() { return unitSellingPrice; }
    public void setUnitSellingPrice(Money unitSellingPrice) { this.unitSellingPrice = unitSellingPrice; }

    public BigDecimal getTvaRate() { return tvaRate; }
    public void setTvaRate(BigDecimal tvaRate) { this.tvaRate = tvaRate; }

    public String getPackagingType() { return packagingType; }
    public void setPackagingType(String packagingType) { this.packagingType = packagingType; }

    public String getPackagingSize() { return packagingSize; }
    public void setPackagingSize(String packagingSize) { this.packagingSize = packagingSize; }

    public Integer getUnitsPerPack() { return unitsPerPack; }
    public void setUnitsPerPack(Integer unitsPerPack) { this.unitsPerPack = unitsPerPack; }

    public Integer getShelfLifeDays() { return shelfLifeDays; }
    public void setShelfLifeDays(Integer shelfLifeDays) { this.shelfLifeDays = shelfLifeDays; }

    public String getStorageTemperature() { return storageTemperature; }
    public void setStorageTemperature(String storageTemperature) { this.storageTemperature = storageTemperature; }

    public Long getProductionLineId() { return productionLineId; }
    public void setProductionLineId(Long productionLineId) { this.productionLineId = productionLineId; }

    public String getProductionLineName() { return productionLineName; }
    public void setProductionLineName(String productionLineName) { this.productionLineName = productionLineName; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FinishedProduct that = (FinishedProduct) o;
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