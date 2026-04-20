package com.giplait.inventory.domain.valueobject;

import java.util.Objects;

/**
 * Value Object représentant l'identifiant unique d'un produit (SKU).
 *
 * Pourquoi un Value Object ?
 * - Immutabilité : Une fois créé, le SKU ne change jamais
 * - Égalité par valeur, pas par référence
 */

public class SKU {
    private final String value ;

    public SKU(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU ne peut pas être vide");
        }
        // ACCEPTE N'IMPORTE QUELLE VALEUR NON VIDE
        this.value = value.toUpperCase();
    }

    public String getValue() { return value; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SKU sku = (SKU) o;
        return Objects.equals(value, sku.value);
    }

    @Override
    public int hashCode() { return Objects.hash(value); }

    @Override
    public String toString() { return value; }
}