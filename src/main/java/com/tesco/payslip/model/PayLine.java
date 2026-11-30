package com.tesco.payslip.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * One line printed on a payslip, e.g. "Base pay  450.00" or "Pension  22.50".
 * Amount is always stored rounded to 2 decimal places (pence/paise).
 */
public final class PayLine {

    private final String description;
    private final BigDecimal amount;

    public PayLine(String description, BigDecimal amount) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
        Objects.requireNonNull(amount, "amount");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative: " + amount);
        }
        this.description = description;
        this.amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    @Override
    public String toString() {
        return description + " " + amount;
    }
}