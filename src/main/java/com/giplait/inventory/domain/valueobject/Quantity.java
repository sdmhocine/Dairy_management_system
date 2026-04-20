package com.giplait.inventory.domain.valueobject;

// SUPPRIMÉ : import kotlin.Unit;  <-- C'est cette ligne qui causait l'erreur

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Value Object représentant une quantité avec son unité.
 */
public class Quantity {
    private final BigDecimal value;
    private final Unit unit; // Utilise l'énumération interne ci-dessous

    public enum Unit {
        LITER("L", "Litre"),
        KILOGRAM("KG", "Kilogramme"),
        PIECE("PC", "Pièce"),
        UNIT("U", "Unité");

        private final String code;
        private final String name;

        Unit(String code, String name) {
            this.code = code;
            this.name = name;
        }

        public String getCode() { return code; }
        public String getName() { return name; }
    }

    public Quantity(BigDecimal value, Unit unit) {
        if (value == null) {
            throw new IllegalArgumentException("La quantité ne peut pas être nulle");
        }
        if (unit == null) { // Bonne pratique : vérifier aussi l'unité
            throw new IllegalArgumentException("L'unité ne peut pas être nulle");
        }
        if (value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        }
        this.value = value.setScale(3, RoundingMode.HALF_UP);
        this.unit = unit;
    }

    // ... Le reste de tes méthodes (add, subtract, etc.) est correct

    public static Quantity liters(BigDecimal value) {
        return new Quantity(value, Unit.LITER);
    }

    public static Quantity kilograms(BigDecimal value) {
        return new Quantity(value, Unit.KILOGRAM);
    }

    public static Quantity pieces(int value) {
        return new Quantity(BigDecimal.valueOf(value), Unit.PIECE);
    }

    public Quantity add(Quantity other) {
        if (!this.unit.equals(other.unit)) {
            throw new IllegalArgumentException("Unités différentes: " + this.unit + " vs " + other.unit);
        }
        return new Quantity(this.value.add(other.value), this.unit);
    }

    public Quantity subtract(Quantity other) {
        if (!this.unit.equals(other.unit)) {
            throw new IllegalArgumentException("Unités différentes");
        }
        BigDecimal result = this.value.subtract(other.value);
        if (result.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Stock insuffisant");
        }
        return new Quantity(result, this.unit);
    }

    public BigDecimal getValue() { return value; }
    public Unit getUnit() { return unit; }

    @Override
    public String toString() {
        return value + " " + unit.getCode();
    }
}