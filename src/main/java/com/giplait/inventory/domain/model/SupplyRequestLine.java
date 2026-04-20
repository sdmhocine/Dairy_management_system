package com.giplait.inventory.domain.model;

import java.math.BigDecimal;

public class SupplyRequestLine {

    private Long id;
    private Long requestId;
    private Long rawMaterialId;
    private String rawMaterialSku;
    private String rawMaterialName;
    private String unit;
    private BigDecimal quantityRequested;
    private BigDecimal quantityDelivered;
    private String batchNumber;
    private String notes;

    public SupplyRequestLine() {
        this.quantityDelivered = BigDecimal.ZERO;
    }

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

    public BigDecimal getQuantityRequested() { return quantityRequested; }
    public void setQuantityRequested(BigDecimal quantityRequested) { this.quantityRequested = quantityRequested; }

    public BigDecimal getQuantityDelivered() { return quantityDelivered; }
    public void setQuantityDelivered(BigDecimal quantityDelivered) { this.quantityDelivered = quantityDelivered; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isFullyDelivered() {
        return quantityDelivered.compareTo(quantityRequested) >= 0;
    }
}