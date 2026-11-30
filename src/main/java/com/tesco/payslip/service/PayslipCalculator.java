package com.tesco.payslip.service;

import com.tesco.payslip.component.PayComponent;
import com.tesco.payslip.component.PayComponentType;
import com.tesco.payslip.component.PayContext;
import com.tesco.payslip.model.Employee;
import com.tesco.payslip.model.PayLine;
import com.tesco.payslip.model.PaySlip;
import com.tesco.payslip.model.Shift;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Builds a payslip by running every pay component.
 * Step 1: run all EARNING components and add them up -> gross pay.
 * Step 2: run all DEDUCTION components (they can use gross pay).
 * This class never needs to change when a new bonus, allowance or deduction is added.
 */
public final class PayslipCalculator {

    private final List<PayComponent> earningComponents;
    private final List<PayComponent> deductionComponents;

    public PayslipCalculator(List<PayComponent> components) {
        if (components == null || components.isEmpty()) {
            throw new IllegalArgumentException("At least one pay component is required");
        }
        List<PayComponent> earnings = new ArrayList<>();
        List<PayComponent> deductions = new ArrayList<>();
        for (PayComponent component : components) {
            Objects.requireNonNull(component, "components must not contain null");
            if (component.getType() == PayComponentType.EARNING) {
                earnings.add(component);
            } else {
                deductions.add(component);
            }
        }
        this.earningComponents = List.copyOf(earnings);
        this.deductionComponents = List.copyOf(deductions);
    }

    public PaySlip calculate(Employee employee, List<Shift> shifts) {
        Objects.requireNonNull(employee, "employee");
        Objects.requireNonNull(shifts, "shifts");
        for (Shift shift : shifts) {
            Objects.requireNonNull(shift, "shifts must not contain null");
        }

        // Step 1: earnings (gross is not known yet, so it is ZERO in this context)
        PayContext earningContext = new PayContext(employee, shifts, BigDecimal.ZERO);
        List<PayLine> earnings = run(earningComponents, earningContext);
        BigDecimal gross = total(earnings);

        // Step 2: deductions, which may depend on gross pay
        PayContext deductionContext = new PayContext(employee, shifts, gross);
        List<PayLine> deductions = run(deductionComponents, deductionContext);

        return new PaySlip(employee, earnings, deductions);
    }

    private static List<PayLine> run(List<PayComponent> components, PayContext context) {
        List<PayLine> lines = new ArrayList<>();
        for (PayComponent component : components) {
            Optional<PayLine> line = component.calculate(context);
            line.ifPresent(lines::add);
        }
        return lines;
    }

    private static BigDecimal total(List<PayLine> lines) {
        BigDecimal sum = BigDecimal.ZERO;
        for (PayLine line : lines) {
            sum = sum.add(line.getAmount());
        }
        return sum;
    }
}