package com.giplait.inventory.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ProductionLine {

    public enum LineType {
        LAIT_LBEN("Lait et Lben"),
        YAOURT("Yaourt"),
        CREME_BEURRE("Crème et Beurre"),
        FROMAGE("Fromage");

        private final String label;
        LineType(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    private Long id;
    private String code;
    private String name;
    private LineType lineType;
    private String description;
    private BigDecimal capacityPerHour;
    private boolean active;
    private LocalDateTime createdAt;

    public ProductionLine() {}

    public ProductionLine(String code, String name, LineType lineType) {
        this.code = code;
        this.name = name;
        this.lineType = lineType;
        this.active = true;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LineType getLineType() { return lineType; }
    public void setLineType(LineType lineType) { this.lineType = lineType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getCapacityPerHour() { return capacityPerHour; }
    public void setCapacityPerHour(BigDecimal capacityPerHour) { this.capacityPerHour = capacityPerHour; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getLineTypeLabel() { return lineType != null ? lineType.getLabel() : ""; }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}