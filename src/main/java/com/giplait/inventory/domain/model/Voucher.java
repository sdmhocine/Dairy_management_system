package com.giplait.inventory.domain.model;

import java.time.LocalDateTime;

public class Voucher {

    public enum VoucherType {
        RECEPTION_LAIT("Bon de Réception Lait"),
        RECEPTION_MARCHANDISE("Bon de Réception Marchandise"),
        VALIDATION_SMP("Bon de Validation SMP"),
        SUPPLY_REQUEST("Bon de Sortie Matière Première"),
        PURCHASE_REQUEST("Demande d'Achat"),
        PRODUCTION_DECLARATION("Déclaration de Production"),
        CLIENT_ORDER("Commande Client"),
        DELIVERY_NOTE("Bon de Livraison"),
        PURCHASE_ORDER("Bon de Commande Fournisseur"),
        PAYMENT_VOUCHER("Bon de Paiement");

        private final String label;

        VoucherType(String label) {
            this.label = label;
        }

        public String getLabel() { return label; }
    }

    public enum VoucherStatus {
        GENERATED("Généré"),
        PRINTED("Imprimé"),
        SENT("Envoyé"),
        ARCHIVED("Archivé");

        private final String label;

        VoucherStatus(String label) {
            this.label = label;
        }

        public String getLabel() { return label; }
    }

    private Long id;
    private String voucherNumber;
    private VoucherType voucherType;
    private Long referenceId;
    private String referenceNumber;
    private LocalDateTime generatedDate;
    private Integer generatedBy;
    private String generatedByName;
    private String filePath;
    private VoucherStatus status;
    private String notes;
    private LocalDateTime createdAt;

    public Voucher() {
        this.generatedDate = LocalDateTime.now();
        this.status = VoucherStatus.GENERATED;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getVoucherNumber() { return voucherNumber; }
    public void setVoucherNumber(String voucherNumber) { this.voucherNumber = voucherNumber; }

    public VoucherType getVoucherType() { return voucherType; }
    public void setVoucherType(VoucherType voucherType) { this.voucherType = voucherType; }

    public Long getReferenceId() { return referenceId; }
    public void setReferenceId(Long referenceId) { this.referenceId = referenceId; }

    public String getReferenceNumber() { return referenceNumber; }
    public void setReferenceNumber(String referenceNumber) { this.referenceNumber = referenceNumber; }

    public LocalDateTime getGeneratedDate() { return generatedDate; }
    public void setGeneratedDate(LocalDateTime generatedDate) { this.generatedDate = generatedDate; }

    public Integer getGeneratedBy() { return generatedBy; }
    public void setGeneratedBy(Integer generatedBy) { this.generatedBy = generatedBy; }

    public String getGeneratedByName() { return generatedByName; }
    public void setGeneratedByName(String generatedByName) { this.generatedByName = generatedByName; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public VoucherStatus getStatus() { return status; }
    public void setStatus(VoucherStatus status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getStatusLabel() { return status != null ? status.getLabel() : ""; }
    public String getTypeLabel() { return voucherType != null ? voucherType.getLabel() : ""; }
}