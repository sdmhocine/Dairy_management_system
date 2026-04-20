package com.giplait.inventory.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PurchaseRequestVoucherDTO {

    private String requestNumber;
    private LocalDateTime requestDate;
    private String urgency;
    private String supplierName;
    private String productName;
    private String productSku;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal estimatedPrice;
    private String reason;
    private String requesterName;
    private String notes;
    private String status;

    public PurchaseRequestVoucherDTO() {}

    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

    public String getFormattedDate() {
        return requestDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public String getUrgencyLabel() {
        switch (urgency) {
            case "TRES_URGENT": return "🔴 TRÈS URGENT";
            case "URGENT": return "🟠 URGENT";
            default: return "🟢 NORMAL";
        }
    }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public BigDecimal getEstimatedPrice() { return estimatedPrice; }
    public void setEstimatedPrice(BigDecimal estimatedPrice) { this.estimatedPrice = estimatedPrice; }

    public BigDecimal getTotalPrice() {
        if (quantity != null && estimatedPrice != null) {
            return quantity.multiply(estimatedPrice);
        }
        return BigDecimal.ZERO;
    }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStatusLabel() {
        switch (status) {
            case "BROUILLON": return "📝 BROUILLON - À COMPLÉTER";
            case "EN_ATTENTE": return "⏳ EN ATTENTE DE VALIDATION";
            case "APPROUVE": return "✅ APPROUVÉ";
            case "REFUSE": return "❌ REFUSÉ";
            default: return status;
        }
    }
}