// File: src/main/java/com/giplait/inventory/domain/model/MilkAnalysis.java
package com.giplait.inventory.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MilkAnalysis {

    private Long id;
    private Long receptionId;
    private String analysisNumber;
    private LocalDateTime analysisDate;
    private BigDecimal fatContent;
    private BigDecimal proteinContent;
    private BigDecimal acidity;
    private BigDecimal density;
    private Boolean antibiotics;
    private BigDecimal ph;
    private Boolean isCompliant;
    private String rejectionReason;
    private Integer analyzedBy;
    private String analyzedByName;
    private Integer validatedBy;
    private LocalDateTime validatedAt;
    private String notes;
    private LocalDateTime createdAt;

    // For display from joined queries
    private String receptionNumber;
    private String supplierName;
    private BigDecimal measuredVolume;

    public MilkAnalysis() {
        this.analysisDate = LocalDateTime.now();
        this.isCompliant = false;
        this.antibiotics = false;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReceptionId() { return receptionId; }
    public void setReceptionId(Long receptionId) { this.receptionId = receptionId; }

    public String getAnalysisNumber() { return analysisNumber; }
    public void setAnalysisNumber(String analysisNumber) { this.analysisNumber = analysisNumber; }

    public LocalDateTime getAnalysisDate() { return analysisDate; }
    public void setAnalysisDate(LocalDateTime analysisDate) { this.analysisDate = analysisDate; }

    public BigDecimal getFatContent() { return fatContent; }
    public void setFatContent(BigDecimal fatContent) { this.fatContent = fatContent; }

    public BigDecimal getProteinContent() { return proteinContent; }
    public void setProteinContent(BigDecimal proteinContent) { this.proteinContent = proteinContent; }

    public BigDecimal getAcidity() { return acidity; }
    public void setAcidity(BigDecimal acidity) { this.acidity = acidity; }

    public BigDecimal getDensity() { return density; }
    public void setDensity(BigDecimal density) { this.density = density; }

    public Boolean getAntibiotics() { return antibiotics; }
    public void setAntibiotics(Boolean antibiotics) { this.antibiotics = antibiotics; }

    public BigDecimal getPh() { return ph; }
    public void setPh(BigDecimal ph) { this.ph = ph; }

    public Boolean getIsCompliant() { return isCompliant; }
    public void setIsCompliant(Boolean isCompliant) { this.isCompliant = isCompliant; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public Integer getAnalyzedBy() { return analyzedBy; }
    public void setAnalyzedBy(Integer analyzedBy) { this.analyzedBy = analyzedBy; }

    public String getAnalyzedByName() { return analyzedByName; }
    public void setAnalyzedByName(String analyzedByName) { this.analyzedByName = analyzedByName; }

    public Integer getValidatedBy() { return validatedBy; }
    public void setValidatedBy(Integer validatedBy) { this.validatedBy = validatedBy; }

    public LocalDateTime getValidatedAt() { return validatedAt; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Display fields
    public String getReceptionNumber() { return receptionNumber; }
    public void setReceptionNumber(String receptionNumber) { this.receptionNumber = receptionNumber; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public BigDecimal getMeasuredVolume() { return measuredVolume; }
    public void setMeasuredVolume(BigDecimal measuredVolume) { this.measuredVolume = measuredVolume; }

    public String getComplianceLabel() {
        return isCompliant != null && isCompliant ? "✅ CONFORME" : "❌ NON CONFORME";
    }

    public String getComplianceStyle() {
        return isCompliant != null && isCompliant ?
                "-fx-text-fill: green; -fx-font-weight: bold;" :
                "-fx-text-fill: red; -fx-font-weight: bold;";
    }
}