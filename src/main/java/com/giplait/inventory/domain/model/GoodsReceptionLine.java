package com.giplait.inventory.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class GoodsReceptionLine {

    public enum ProductCategory {
        MP("Matière Première"),
        EMB("Emballage"),
        PR("Pièce de Rechange"),
        ING("Ingrédient"),
        CHIM("Produit Chimique"),
        AUTRE("Autre");

        private final String label;
        ProductCategory(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum Condition {
        BON("Bon état"),
        ENDOMMAGE("Endommagé"),
        AVARIE("Avarie");

        private final String label;
        Condition(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum LineStatus {
        EN_ATTENTE("En attente"),
        ACCEPTE("Accepté"),
        REFUSE("Refusé"),
        ACCEPTE_PARTIEL("Accepté partiel");

        private final String label;
        LineStatus(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private Long id;
    private Long receptionId;
    private Integer lineNumber;
    private Long productId;
    private String productSku;
    private String productName;
    private ProductCategory productCategory;
    private String unit;
    private BigDecimal quantityDeclared;
    private BigDecimal quantityReceived;
    private BigDecimal quantityAccepted;
    private BigDecimal quantityRejected;
    private String batchNumber;
    private LocalDate expiryDate;
    private LocalDate manufacturingDate;
    private Condition condition;
    private LineStatus status;
    private BigDecimal unitPrice;
    private String notes;

    public GoodsReceptionLine() {
        this.lineNumber = 1;
        this.quantityRejected = BigDecimal.ZERO;
        this.condition = Condition.BON;
        this.status = LineStatus.EN_ATTENTE;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReceptionId() { return receptionId; }
    public void setReceptionId(Long receptionId) { this.receptionId = receptionId; }

    public Integer getLineNumber() { return lineNumber; }
    public void setLineNumber(Integer lineNumber) { this.lineNumber = lineNumber; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public ProductCategory getProductCategory() { return productCategory; }
    public void setProductCategory(ProductCategory productCategory) { this.productCategory = productCategory; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public BigDecimal getQuantityDeclared() { return quantityDeclared; }
    public void setQuantityDeclared(BigDecimal quantityDeclared) { this.quantityDeclared = quantityDeclared; }

    public BigDecimal getQuantityReceived() { return quantityReceived; }
    public void setQuantityReceived(BigDecimal quantityReceived) { this.quantityReceived = quantityReceived; }

    public BigDecimal getQuantityAccepted() { return quantityAccepted; }
    public void setQuantityAccepted(BigDecimal quantityAccepted) { this.quantityAccepted = quantityAccepted; }

    public BigDecimal getQuantityRejected() { return quantityRejected; }
    public void setQuantityRejected(BigDecimal quantityRejected) { this.quantityRejected = quantityRejected; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }

    public LocalDate getManufacturingDate() { return manufacturingDate; }
    public void setManufacturingDate(LocalDate manufacturingDate) { this.manufacturingDate = manufacturingDate; }

    public Condition getCondition() { return condition; }
    public void setCondition(Condition condition) { this.condition = condition; }

    public LineStatus getStatus() { return status; }
    public void setStatus(LineStatus status) { this.status = status; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getConditionLabel() { return condition != null ? condition.getLabel() : ""; }

    public String getStatusLabel() { return status != null ? status.getLabel() : ""; }
}