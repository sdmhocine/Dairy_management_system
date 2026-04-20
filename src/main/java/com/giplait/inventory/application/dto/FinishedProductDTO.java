package com.giplait.inventory.application.dto;

import com.giplait.inventory.domain.model.FinishedProduct;
import com.giplait.inventory.domain.valueobject.Money;
import com.giplait.inventory.domain.valueobject.Quantity;
import com.giplait.inventory.domain.valueobject.SKU;

import java.math.BigDecimal;

public class FinishedProductDTO {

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
    private BigDecimal unitProductionCost;
    private BigDecimal unitSellingPrice;
    private BigDecimal tvaRate;
    private String packagingType;
    private String packagingSize;
    private Integer unitsPerPack;
    private Integer shelfLifeDays;
    private String storageTemperature;
    private Long productionLineId;
    private String productionLineName;
    private boolean active;
    private boolean lowStock;
    private boolean outOfStock;

    public FinishedProductDTO() {}

    public FinishedProductDTO(FinishedProduct product) {
        this.id = product.getId();
        this.sku = product.getSku().getValue();
        this.name = product.getName();
        this.description = product.getDescription();
        this.category = product.getCategory().name();
        this.categoryLabel = product.getCategory().getLabel();
        this.currentStock = product.getCurrentStock().getValue();
        this.unit = product.getCurrentStock().getUnit().getCode();
        this.minStock = product.getMinStock().getValue();
        this.maxStock = product.getMaxStock() != null ? product.getMaxStock().getValue() : null;
        this.unitProductionCost = product.getUnitProductionCost() != null ?
                product.getUnitProductionCost().getAmount() : null;
        this.unitSellingPrice = product.getUnitSellingPrice() != null ?
                product.getUnitSellingPrice().getAmount() : null;
        this.tvaRate = product.getTvaRate();
        this.packagingType = product.getPackagingType();
        this.packagingSize = product.getPackagingSize();
        this.unitsPerPack = product.getUnitsPerPack();
        this.shelfLifeDays = product.getShelfLifeDays();
        this.storageTemperature = product.getStorageTemperature();
        this.productionLineId = product.getProductionLineId();
        this.productionLineName = product.getProductionLineName();
        this.active = product.isActive();
        this.lowStock = product.isLowStock();
        this.outOfStock = product.isOutOfStock();
    }

    public FinishedProduct toFinishedProduct() {
        SKU skuObj = new SKU(this.sku);
        FinishedProduct.FinishedProductCategory cat = FinishedProduct.FinishedProductCategory.valueOf(this.category);
        Quantity.Unit unitObj = mapUnit(this.unit);
        Quantity initialStock = new Quantity(this.currentStock != null ? this.currentStock : BigDecimal.ZERO, unitObj);

        FinishedProduct product = new FinishedProduct(skuObj, this.name, cat, initialStock);
        product.setId(this.id);
        product.setDescription(this.description);
        product.setMinStock(new Quantity(this.minStock, unitObj));

        if (this.maxStock != null) {
            product.setMaxStock(new Quantity(this.maxStock, unitObj));
        }

        if (this.unitProductionCost != null) {
            product.setUnitProductionCost(Money.DZD(this.unitProductionCost));
        }
        if (this.unitSellingPrice != null) {
            product.setUnitSellingPrice(Money.DZD(this.unitSellingPrice));
        }

        product.setTvaRate(this.tvaRate);
        product.setPackagingType(this.packagingType);
        product.setPackagingSize(this.packagingSize);
        product.setUnitsPerPack(this.unitsPerPack);
        product.setShelfLifeDays(this.shelfLifeDays);
        product.setStorageTemperature(this.storageTemperature);
        product.setProductionLineId(this.productionLineId);
        product.setProductionLineName(this.productionLineName);
        product.setActive(this.active);

        return product;
    }

    private Quantity.Unit mapUnit(String unitCode) {
        return switch (unitCode) {
            case "L" -> Quantity.Unit.LITER;
            case "KG" -> Quantity.Unit.KILOGRAM;
            case "PC", "UNITE", "CARTON", "PALETTE" -> Quantity.Unit.PIECE;
            default -> Quantity.Unit.UNIT;
        };
    }

    public String getStockStatus() {
        if (Boolean.TRUE.equals(outOfStock)) return "RUPTURE";
        if (Boolean.TRUE.equals(lowStock)) return "STOCK BAS";
        return "NORMAL";
    }

    public BigDecimal getPriceTTC() {
        if (unitSellingPrice == null || tvaRate == null) return BigDecimal.ZERO;
        return unitSellingPrice.multiply(BigDecimal.ONE.add(tvaRate.divide(new BigDecimal("100"))));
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

    public BigDecimal getUnitProductionCost() { return unitProductionCost; }
    public void setUnitProductionCost(BigDecimal unitProductionCost) { this.unitProductionCost = unitProductionCost; }

    public BigDecimal getUnitSellingPrice() { return unitSellingPrice; }
    public void setUnitSellingPrice(BigDecimal unitSellingPrice) { this.unitSellingPrice = unitSellingPrice; }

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

    // For backward compatibility with code expecting getProductionLine()
    public String getProductionLine() { return productionLineName; }
    public void setProductionLine(String productionLine) { this.productionLineName = productionLine; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isLowStock() { return lowStock; }
    public void setLowStock(boolean lowStock) { this.lowStock = lowStock; }

    public boolean isOutOfStock() { return outOfStock; }
    public void setOutOfStock(boolean outOfStock) { this.outOfStock = outOfStock; }
}