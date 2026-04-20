package com.giplait.inventory.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MovementVoucherDTO {

    private String voucherNumber;
    private LocalDateTime date;
    private String movementType;
    private String source;
    private String destination;
    private String productName;
    private String productSku;
    private BigDecimal quantity;
    private String unit;
    private String reason;
    private String userName;
    private String notes;

    private static int counter = 1;
    private static final String PREFIX = "BM";

    public MovementVoucherDTO() {
        this.voucherNumber = generateVoucherNumber();
        this.date = LocalDateTime.now();
    }

    public static String generateVoucherNumber() {
        return PREFIX + "-" + System.currentTimeMillis();
    }

    // Getters et Setters
    public String getVoucherNumber() { return voucherNumber; }
    public void setVoucherNumber(String voucherNumber) { this.voucherNumber = voucherNumber; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getFormattedDate() {
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getMovementType() { return movementType; }
    public void setMovementType(String movementType) { this.movementType = movementType; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getProductSku() { return productSku; }
    public void setProductSku(String productSku) { this.productSku = productSku; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getMovementTypeLabel() {
        switch (movementType) {
            case "ENTREE": return "📥 ENTRÉE DE STOCK";
            case "SORTIE": return "📤 SORTIE DE STOCK";
            case "PERTE": return "⚠️ PERTE DE STOCK";
            default: return movementType;
        }
    }
}