package com.giplait.inventory.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PurchaseRequest {

    public enum Urgency {
        NORMAL("Normal", 7),
        URGENT("Urgent", 3),
        TRES_URGENT("Très urgent", 1);

        private final String label;
        private final int targetDays;

        Urgency(String label, int targetDays) {
            this.label = label;
            this.targetDays = targetDays;
        }

        public String getLabel() { return label; }
        public int getTargetDays() { return targetDays; }
    }

    public enum Status {
        BROUILLON("Brouillon"),
        EN_ATTENTE("En attente Achat"),
        APPROUVE_ACHAT("Approuvé Achat"),
        APPROUVE_COMPTABILITE("Approuvé Comptabilité"),
        REFUSE("Refusé"),
        TRANSFORME_EN_COMMANDE("Transformé en commande");

        private final String label;
        Status(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private Long id;
    private String requestNumber;
    private LocalDateTime requestDate;
    private Urgency urgency;
    private Status status;
    private Integer requestedBy;
    private String requestedByName;
    private Integer approvedByAchat;
    private Integer approvedByCompta;
    private LocalDateTime approvedAt;
    private String notes;
    private List<PurchaseRequestLine> lines = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public PurchaseRequest() {
        this.requestDate = LocalDateTime.now();
        this.urgency = Urgency.NORMAL;
        this.status = Status.EN_ATTENTE;
    }

    public BigDecimal getTotalEstimatedCost() {
        if (lines == null || lines.isEmpty()) return BigDecimal.ZERO;

        return lines.stream()
                .map(PurchaseRequestLine::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime requestDate) { this.requestDate = requestDate; }

    public Urgency getUrgency() { return urgency; }
    public void setUrgency(Urgency urgency) { this.urgency = urgency; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getRequestedBy() { return requestedBy; }
    public void setRequestedBy(Integer requestedBy) { this.requestedBy = requestedBy; }

    public String getRequestedByName() { return requestedByName; }
    public void setRequestedByName(String requestedByName) { this.requestedByName = requestedByName; }

    public Integer getApprovedByAchat() { return approvedByAchat; }
    public void setApprovedByAchat(Integer approvedByAchat) { this.approvedByAchat = approvedByAchat; }

    public Integer getApprovedByCompta() { return approvedByCompta; }
    public void setApprovedByCompta(Integer approvedByCompta) { this.approvedByCompta = approvedByCompta; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public List<PurchaseRequestLine> getLines() { return lines; }
    public void setLines(List<PurchaseRequestLine> lines) { this.lines = lines; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getStatusLabel() { return status != null ? status.getLabel() : ""; }
    public String getUrgencyLabel() { return urgency != null ? urgency.getLabel() : ""; }
}