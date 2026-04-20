package com.giplait.inventory.domain.model;

import java.math.BigDecimal;

public class PurchaseRequestLine {

    private Long id;
    private Long requestId;
    private Long rawMaterialId;
    private String rawMaterialSku;
    private String rawMaterialName;
    private String unit;
    private Long supplierId;
    private String supplierName;
    private BigDecimal quantity;
    private BigDecimal estimatedUnitPrice;
    private String notes;

    public PurchaseRequestLine() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public Long getRawMaterialId() { return rawMaterialId; }
    public void setRawMaterialId(Long rawMaterialId) { this.rawMaterialId = rawMaterialId; }

    public String getRawMaterialSku() { return rawMaterialSku; }
    public void setRawMaterialSku(String rawMaterialSku) { this.rawMaterialSku = rawMaterialSku; }

    public String getRawMaterialName() { return rawMaterialName; }
    public void setRawMaterialName(String rawMaterialName) { this.rawMaterialName = rawMaterialName; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public BigDecimal getEstimatedUnitPrice() { return estimatedUnitPrice; }
    public void setEstimatedUnitPrice(BigDecimal estimatedUnitPrice) { this.estimatedUnitPrice = estimatedUnitPrice; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public BigDecimal getTotalPrice() {
        if (quantity != null && estimatedUnitPrice != null) {
            return quantity.multiply(estimatedUnitPrice);
        }
        return BigDecimal.ZERO;
    }
}