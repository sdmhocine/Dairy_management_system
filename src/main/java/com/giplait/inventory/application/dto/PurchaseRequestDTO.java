package com.giplait.inventory.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PurchaseRequestDTO {

    private Long id;
    private String requestNumber;
    private LocalDateTime requestDate;
    private Long supplierId;
    private String supplierName;
    private String productName;
    private String productSku;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal estimatedPrice;
    private String reason;
    private String urgency; // NORMAL, URGENT, TRES_URGENT
    private String status; // BROUILLON, EN_ATTENTE, APPROUVE, REFUSE
    private Integer requestedBy;
    private String requesterName;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Champs pour produit temporaire (si n'existe pas en base)
    private boolean isNewProduct;
    private String tempSku;
    private String tempCategory;

    public PurchaseRequestDTO() {}

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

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

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getRequestedBy() { return requestedBy; }
    public void setRequestedBy(Integer requestedBy) { this.requestedBy = requestedBy; }

    public String getRequesterName() { return requesterName; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public boolean isNewProduct() { return isNewProduct; }
    public void setNewProduct(boolean isNewProduct) { this.isNewProduct = isNewProduct; }

    public String getTempSku() { return tempSku; }
    public void setTempSku(String tempSku) { this.tempSku = tempSku; }

    public String getTempCategory() { return tempCategory; }
    public void setTempCategory(String tempCategory) { this.tempCategory = tempCategory; }

    // Méthodes utilitaires
    public String getUrgencyLabel() {
        switch (urgency) {
            case "TRES_URGENT": return "🔴 Très urgent";
            case "URGENT": return "🟠 Urgent";
            default: return "🟢 Normal";
        }
    }

    public String getStatusLabel() {
        switch (status) {
            case "BROUILLON": return "📝 Brouillon";
            case "EN_ATTENTE": return "⏳ En attente";
            case "APPROUVE": return "✅ Approuvé";
            case "REFUSE": return "❌ Refusé";
            case "TRANSFORME_EN_COMMANDE": return "📦 Transformé";
            default: return status;
        }
    }
}