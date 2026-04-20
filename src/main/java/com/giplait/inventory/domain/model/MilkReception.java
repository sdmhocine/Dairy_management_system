package com.giplait.inventory.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MilkReception {

    public enum Status {
        EN_ATTENTE("En attente d'analyse"),
        ECHANTILLONNE("Échantillon prélevé"),
        ACCEPTE("Accepté - Transféré au stock"),
        REFUSE("Refusé");

        private final String label;
        Status(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private Long id;
    private String receptionNumber;
    private Long supplierId;  // Changed from Integer to Long
    private String supplierName;
    private LocalDateTime receptionDate;
    private String vehiclePlate;
    private String driverName;
    private BigDecimal declaredVolume;
    private BigDecimal measuredVolume;
    private BigDecimal temperature;
    private Status status;
    private Integer receivedBy;
    private String receivedByName;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public MilkReception() {
        this.receptionDate = LocalDateTime.now();
        this.status = Status.EN_ATTENTE;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReceptionNumber() { return receptionNumber; }
    public void setReceptionNumber(String receptionNumber) { this.receptionNumber = receptionNumber; }

    public Long getSupplierId() { return supplierId; }
    public void setSupplierId(Long supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public LocalDateTime getReceptionDate() { return receptionDate; }
    public void setReceptionDate(LocalDateTime receptionDate) { this.receptionDate = receptionDate; }

    public String getVehiclePlate() { return vehiclePlate; }
    public void setVehiclePlate(String vehiclePlate) { this.vehiclePlate = vehiclePlate; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public BigDecimal getDeclaredVolume() { return declaredVolume; }
    public void setDeclaredVolume(BigDecimal declaredVolume) { this.declaredVolume = declaredVolume; }

    public BigDecimal getMeasuredVolume() { return measuredVolume; }
    public void setMeasuredVolume(BigDecimal measuredVolume) { this.measuredVolume = measuredVolume; }

    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Integer getReceivedBy() { return receivedBy; }
    public void setReceivedBy(Integer receivedBy) { this.receivedBy = receivedBy; }

    public String getReceivedByName() { return receivedByName; }
    public void setReceivedByName(String receivedByName) { this.receivedByName = receivedByName; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getStatusLabel() { return status != null ? status.getLabel() : ""; }

    public String getStatusStyle() {
        if (status == null) return "";
        switch (status) {
            case ACCEPTE: return "-fx-text-fill: green; -fx-font-weight: bold;";
            case REFUSE: return "-fx-text-fill: red; -fx-font-weight: bold;";
            case EN_ATTENTE: return "-fx-text-fill: orange; -fx-font-weight: bold;";
            default: return "";
        }
    }
}