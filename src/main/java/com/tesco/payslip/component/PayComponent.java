package com.tesco.payslip.component;

import com.tesco.payslip.model.PayLine;

import java.util.Optional;

/**
 * One piece of a payslip: base pay, a bonus, an allowance, a deduction...
 * To add a new pay rule, write a new class implementing this interface.
 * No existing class needs to change (Open/Closed Principle).
 */
public interface PayComponent {

    PayComponentType getType();

    /**
     * @return the line to print on the payslip, or empty if this component
     *         does not apply to this employee (e.g. pension for contractors)
     */
    Optional<PayLine> calculate(PayContext context);
}