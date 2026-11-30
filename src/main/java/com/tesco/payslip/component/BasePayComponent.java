package com.tesco.payslip.component;

import com.tesco.payslip.model.ContractType;
import com.tesco.payslip.model.PayLine;
import com.tesco.payslip.model.Shift;
import com.tesco.payslip.rate.Ratecard;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;

/**
 * Base pay = for every shift, (worked minutes / 60) x hourly rate for (contract type, skill).
 */
public final class BasePayComponent implements PayComponent {

    private static final BigDecimal MINUTES_PER_HOUR = BigDecimal.valueOf(60);

    private final Ratecard rateCard;

    public BasePayComponent(Ratecard rateCard) {
        this.rateCard = Objects.requireNonNull(rateCard, "rateCard");
    }

    @Override
    public PayComponentType getType() {
        return PayComponentType.EARNING;
    }

    @Override
    public Optional<PayLine> calculate(PayContext context) {
        ContractType contract = context.getEmployee().getContractType();
        BigDecimal total = BigDecimal.ZERO;
        for (Shift shift : context.getShifts()) {
            BigDecimal hourlyRate = rateCard.getHourlyRate(contract, shift.getSkill());
            // Multiply first, divide last: keeps full precision until the final rounding
            BigDecimal shiftPay = hourlyRate
                    .multiply(BigDecimal.valueOf(shift.getWorkedMinutes()))
                    .divide(MINUTES_PER_HOUR, 4, RoundingMode.HALF_UP);
            total = total.add(shiftPay);
        }
        return Optional.of(new PayLine("Base pay", total));
    }
}