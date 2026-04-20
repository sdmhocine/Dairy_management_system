package com.giplait.inventory.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GoodsReception {

    public enum ReceptionType {
        EMBALLAGE("Emballage"),
        POUDRE_LAIT("Poudre de lait"),
        INGREDIENT("Ingrédient"),
        PIECE_RECHANGE("Pièce de rechange"),
        PRODUIT_CHIMIQUE("Produit chimique"),
        AUTRE("Autre");

        private final String label;
        ReceptionType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public enum Status {
        EN_ATTENTE("En attente SMP"),
        EN_COURS_VALIDATION("En cours de validation"),
        ACCEPTE("Accepté"),
        REFUSE("Refusé"),
        ACCEPTE_PARTIEL("Accepté partiellement");

        private final String label;
        Status(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private Long id;
    private String receptionNumber;
    private ReceptionType receptionType;
    private Long supplierId;
    private String supplierName;
    private LocalDateTime receptionDate;
    private String deliveryNoteNumber;
    private String invoiceNumber;
    private String vehiclePlate;
    private String driverName;
    private Status status;
    private Integer receivedBy;
    private String receivedByName;
    private Integer validatedBy;
    private String validatedByName;
    private LocalDateTime validatedAt;
    private Boolean hasCertificate;
    private String certificateNumber;
    private String notes;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<GoodsReceptionLine> lines = new ArrayList<>();

    public GoodsReception() {
        this.receptionDate = LocalDateTime.now();
        this.status = Status.EN_ATTENTE;
        this.hasCertificate = false;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReceptionNumber() { return receptionNumber; }
    public void setReceptionNumber(String receptionNumber) { this.receptionNumber = receptionNumber; }

    public ReceptionType getReceptionType() { return receptionType; }
    public void setReceptionType(ReceptionType receptionType) { this.receptionType = receptionType; }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public LocalDateTime getReceptionDate() { return receptionDate; }
    public void setReceptionDate(LocalDateTime receptionDate) { this.receptionDate = receptionDate; }

    public String getDeliveryNoteNumber() { return deliveryNoteNumber; }
    public void setDeliveryNoteNumber(String deliveryNoteNumber) { this.deliveryNoteNumber = deliveryNoteNumber; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public String getVehiclePlate() { return vehiclePlate; }
    public void setVehiclePlate(String vehiclePlate) { this.vehiclePlate = vehiclePlate; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getReceivedBy() { return receivedBy; }
    public void setReceivedBy(Integer receivedBy) { this.receivedBy = receivedBy; }

    public String getReceivedByName() { return receivedByName; }
    public void setReceivedByName(String receivedByName) { this.receivedByName = receivedByName; }

    public Integer getValidatedBy() { return validatedBy; }
    public void setValidatedBy(Integer validatedBy) { this.validatedBy = validatedBy; }

    public String getValidatedByName() { return validatedByName; }
    public void setValidatedByName(String validatedByName) { this.validatedByName = validatedByName; }

    public LocalDateTime getValidatedAt() { return validatedAt; }
    public void setValidatedAt(LocalDateTime validatedAt) { this.validatedAt = validatedAt; }

    public Boolean getHasCertificate() { return hasCertificate; }
    public void setHasCertificate(Boolean hasCertificate) { this.hasCertificate = hasCertificate; }

    public String getCertificateNumber() { return certificateNumber; }
    public void setCertificateNumber(String certificateNumber) { this.certificateNumber = certificateNumber; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<GoodsReceptionLine> getLines() { return lines; }
    public void setLines(List<GoodsReceptionLine> lines) { this.lines = lines; }

    public String getStatusLabel() { return status != null ? status.getLabel() : ""; }

    public String getStatusStyle() {
        if (status == null) return "";
        switch (status) {
            case ACCEPTE: return "-fx-text-fill: green; -fx-font-weight: bold;";
            case REFUSE: return "-fx-text-fill: red; -fx-font-weight: bold;";
            case EN_ATTENTE: return "-fx-text-fill: orange; -fx-font-weight: bold;";
            case EN_COURS_VALIDATION: return "-fx-text-fill: blue; -fx-font-weight: bold;";
            case ACCEPTE_PARTIEL: return "-fx-text-fill: #e67e22; -fx-font-weight: bold;";
            default: return "";
        }
    }
}