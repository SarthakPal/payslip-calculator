package com.tesco.payslip.component;

import com.tesco.payslip.model.ContractType;
import com.tesco.payslip.model.PayLine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * A percentage of gross pay taken away, e.g. "Pension 5%", optionally only for some contract types.
 * Example of a deduction added WITHOUT touching any existing class.
 */
public final class PercentageDeductionComponent implements PayComponent {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final String description;
    private final BigDecimal percentage;
    private final Set<ContractType> eligibleContracts;

    public PercentageDeductionComponent(String description, String percentage, Set<ContractType> eligibleContracts) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description must not be blank");
        }
        this.description = description;
        this.percentage = new BigDecimal(Objects.requireNonNull(percentage, "percentage"));
        if (this.percentage.signum() < 0 || this.percentage.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("percentage must be between 0 and 100: " + percentage);
        }
        if (eligibleContracts == null || eligibleContracts.isEmpty()) {
            throw new IllegalArgumentException("eligibleContracts must not be empty");
        }
        this.eligibleContracts = Set.copyOf(EnumSet.copyOf(eligibleContracts));
    }

    @Override
    public PayComponentType getType() {
        return PayComponentType.DEDUCTION;
    }

    @Override
    public Optional<PayLine> calculate(PayContext context) {
        if (!eligibleContracts.contains(context.getEmployee().getContractType())) {
            return Optional.empty();
        }
        BigDecimal amount = context.getGrossPay()
                .multiply(percentage)
                .divide(HUNDRED, 4, RoundingMode.HALF_UP);
        return Optional.of(new PayLine(description + " (" + percentage.stripTrailingZeros().toPlainString() + "%)", amount));
    }
}