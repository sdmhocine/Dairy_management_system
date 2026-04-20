package com.giplait.inventory.domain.valueobject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * Value Object représentant une valeur monétaire.
 */
public class Money {

    private final BigDecimal amount ;
    private final Currency currency ;

    public Money(BigDecimal amount, Currency currency) {
        // Si amount est null, on le traite comme ZERO
        BigDecimal safeAmount = (amount == null) ? BigDecimal.ZERO : amount;

        if (safeAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le montant ne peut pas être négatif");
        }
        this.amount = safeAmount.setScale(2, RoundingMode.HALF_UP);
        this.currency = currency != null ? currency : Currency.getInstance("DZD");
    }

    public static Money DZD(BigDecimal amount) {
        return new Money(amount, Currency.getInstance("DZD"));
    }

    public static Money zero() {
        return new Money(BigDecimal.ZERO, Currency.getInstance("DZD"));
    }

    public Money add(Money other) {
        if (!this.currency.equals(other.currency)) {
            throw new IllegalArgumentException("Devises différentes");
        }
        return new Money(this.amount.add(other.amount), this.currency);
    }

    public Money multiply(BigDecimal multiplier) {
        return new Money(this.amount.multiply(multiplier), this.currency);
    }

    public BigDecimal getAmount() { return amount; }
    public Currency getCurrency() { return currency; }

    @Override
    public String toString() {
        return currency.getSymbol() + " " + amount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return amount.compareTo(money.amount) == 0 &&
                Objects.equals(currency, money.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }
}