package com.tesco.payslip.component;

import com.tesco.payslip.model.ContractType;
import com.tesco.payslip.model.PayLine;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * A fixed amount added to pay, e.g. "Travel allowance 50.00", optionally only for some contract types.
 * Example of an allowance added WITHOUT touching BasePayComponent or the calculator.
 */
public final class FixedAllowanceComponent implements PayComponent {

    private final String description;
    private final BigDecimal amount;
    private final Set<ContractType> eligibleContracts;

    public FixedAllowanceComponent(String description, String amount, Set<ContractType> eligibleContracts) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
        this.description = description;
        this.amount = new BigDecimal(Objects.requireNonNull(amount, "amount"));
        if (this.amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative: " + amount);
        }
        if (eligibleContracts == null || eligibleContracts.isEmpty()) {
            throw new IllegalArgumentException("eligibleContracts must not be empty");
        }
        this.eligibleContracts = Set.copyOf(EnumSet.copyOf(eligibleContracts));
    }

    @Override
    public PayComponentType getType() {
        return PayComponentType.EARNING;
    }

    @Override
    public Optional<PayLine> calculate(PayContext context) {
        if (!eligibleContracts.contains(context.getEmployee().getContractType())) {
            return Optional.empty();
        }
        return Optional.of(new PayLine(description, amount));
    }
}