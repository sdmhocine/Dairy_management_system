package com.giplait.inventory.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class StockMovementDTO {

    private Long id;
    private String movementType;           // RECEIPT, ISSUE, TRANSFER, LOSS

    // SOURCE (d'où vient le produit)
    private String sourceType;              // FOURNISSEUR, PRODUCTION, WAREHOUSE, CLIENT
    private Integer sourceId;
    private String sourceName;

    // DESTINATION (où va le produit)
    private String destinationType;         // CLIENT, PRODUCTION, WAREHOUSE, LABO, MAINTENANCE
    private Integer destinationId;
    private String destinationName;

    private Long productId;
    private String productName;
    private String productSku;
    private String productCategory;          // RAW_MATERIAL, FINISHED_PRODUCT, PACKAGING, SPARE_PART
    private BigDecimal quantity;
    private String unit;
    private LocalDateTime movementDate;
    private Integer userId;
    private String userName;

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getMovementType() { return movementType; }
    public void setMovementType(String movementType) { this.movementType = movementType; }

    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }

    public Integer getSourceId() { return sourceId; }
    public void setSourceId(Integer sourceId) { this.sourceId = sourceId; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public String getDestinationType() { return destinationType; }
    public void setDestinationType(String destinationType) { this.destinationType = destinationType; }

    public Integer getDestinationId() { return destinationId; }
    public void setDestinationId(Integer destinationId) { this.destinationId = destinationId; }

    public String getDestinationName() { return destinationName; }
    public void setDestinationName(String destinationName) { this.destinationName = destinationName; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public String getProductCategory() { return productCategory; }
    public void setProductCategory(String productCategory) { this.productCategory = productCategory; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public LocalDateTime getMovementDate() { return movementDate; }
    public void setMovementDate(LocalDateTime movementDate) { this.movementDate = movementDate; }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    // ========== MÉTHODES UTILITAIRES POUR L'AFFICHAGE ==========

    public String getMovementTypeLabel() {
        switch (movementType) {
            case "RECEIPT": return "📥 Réception";
            case "ISSUE": return "📤 Sortie";
            case "TRANSFER": return "🔄 Transfert";
            case "LOSS": return "⚠️ Perte";
            default: return movementType;
        }
    }

    public String getSourceLabel() {
        if (sourceName != null) return sourceName;
        if (sourceType == null) return "";
        switch (sourceType) {
            case "FOURNISSEUR": return "🏭 Fournisseur";
            case "PRODUCTION": return "⚙️ Production";
            case "WAREHOUSE": return "📦 Entrepôt";
            case "CLIENT": return "👤 Client (retour)";
            case "LIGNE_PRODUCTION": return "🏭 Ligne production";
            default: return sourceType;
        }
    }

    public String getDestinationLabel() {
        if (destinationName != null) return destinationName;
        if (destinationType == null) return "";
        switch (destinationType) {
            case "CLIENT": return "👤 Client";
            case "PRODUCTION": return "⚙️ Production";
            case "WAREHOUSE": return "📦 Entrepôt";
            case "LABO": return "🔬 Laboratoire";
            case "MAINTENANCE": return "🔧 Maintenance";
            case "ADMINISTRATION": return "📋 Administration";
            case "LIGNE_PRODUCTION": return "🏭 Ligne production";
            default: return destinationType;
        }
    }

    public String getFlowDescription() {
        if ("RECEIPT".equals(movementType)) {
            return "De: " + getSourceLabel();
        } else if ("ISSUE".equals(movementType)) {
            return "Vers: " + getDestinationLabel();
        } else if ("TRANSFER".equals(movementType)) {
            return "De: " + getSourceLabel() + " → Vers: " + getDestinationLabel();
        } else {
            return "Perte: " + (sourceName != null ? sourceName : "Stock");
        }
    }

    public String getMovementTypeStyle() {
        switch (movementType) {
            case "RECEIPT": return "-fx-text-fill: green; -fx-font-weight: bold;";
            case "ISSUE": return "-fx-text-fill: orange; -fx-font-weight: bold;";
            case "LOSS": return "-fx-text-fill: red; -fx-font-weight: bold;";
            default: return "";
        }
    }
}