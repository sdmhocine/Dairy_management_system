package com.giplait.inventory.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SupplyRequest {

    public enum Shift {
        MATIN("Matin (6h-14h)"),
        APRES_MIDI("Après-midi (14h-22h)"),
        NUIT("Nuit (22h-6h)");

        private final String label;
        Shift(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum Status {
        BROUILLON("Brouillon"),
        EN_ATTENTE("En attente SMP"),
        PREPARATION("En préparation"),
        LIVRE("Livré"),
        PARTIEL("Livré partiellement"),
        ANNULE("Annulé");

        private final String label;
        Status(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private Long id;
    private String requestNumber;
    private Long productionLineId;
    private String productionLineName;
    private LocalDateTime requestDate;
    private LocalDate requiredDate;
    private Shift shift;
    private Status status;
    private Integer requestedBy;
    private String requestedByName;
    private Integer validatedBy;
    private String validatedByName;
    private LocalDateTime validatedAt;
    private Integer deliveredBy;
    private LocalDateTime deliveredAt;
    private String notes;
    private List<SupplyRequestLine> lines = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public SupplyRequest() {
        this.requestDate = LocalDateTime.now();
        this.requiredDate = LocalDate.now();
        this.shift = Shift.MATIN;
        this.status = Status.EN_ATTENTE;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }

    public Long getProductionLineId() { return productionLineId; }
    public void setProductionLineId(Long productionLineId) { this.productionLineId = productionLineId; }

    public String getProductionLineName() { return productionLineName; }
    public void setProductionLineName(String productionLineName) { this.productionLineName = productionLineName; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

    public LocalDate getRequiredDate() { return requiredDate; }
    public void setRequiredDate(LocalDate requiredDate) { this.requiredDate = requiredDate; }

    public Shift getShift() { return shift; }
    public void setShift(Shift shift) { this.shift = shift; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getRequestedBy() { return requestedBy; }
    public void setRequestedBy(Integer requestedBy) { this.requestedBy = requestedBy; }

    public String getRequestedByName() { return requestedByName; }
    public void setRequestedByName(String requestedByName) { this.requestedByName = requestedByName; }

    public Integer getValidatedBy() { return validatedBy; }
    public void setValidatedBy(Integer validatedBy) { this.validatedBy = validatedBy; }

    public String getValidatedByName() { return validatedByName; }
    public void setValidatedByName(String validatedByName) { this.validatedByName = validatedByName; }

    public LocalDateTime getValidatedAt() { return validatedAt; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }

    public Integer getDeliveredBy() { return deliveredBy; }
    public void setDeliveredBy(Integer deliveredBy) { this.deliveredBy = deliveredBy; }

    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<SupplyRequestLine> getLines() { return lines; }
    public void setLines(List<SupplyRequestLine> lines) { this.lines = lines; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getStatusLabel() { return status != null ? status.getLabel() : ""; }
    public String getShiftLabel() { return shift != null ? shift.getLabel() : ""; }
}