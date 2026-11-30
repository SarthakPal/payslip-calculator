package com.tesco.payslip.component;

import com.tesco.payslip.model.Employee;
import com.tesco.payslip.model.Shift;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Everything a pay component may need, bundled in one object.
 * If a future component needs more data (e.g. pay period dates), add a field here
 * instead of changing the method signature of every component.
 */
public final class PayContext {

    private final Employee employee;
    private final List<Shift> shifts;
    private final BigDecimal grossPay;

    public PayContext(Employee employee, List<Shift> shifts, BigDecimal grossPay) {
        this.employee = Objects.requireNonNull(employee, "employee");
        this.shifts = List.copyOf(shifts);
        this.grossPay = Objects.requireNonNull(grossPay, "grossPay");
    }

    public Employee getEmployee() {
        return employee;
    }

    public List<Shift> getShifts() {
        return shifts;
    }

    /** Total earnings so far. ZERO while earnings are being calculated; the real gross for deductions. */
    public BigDecimal getGrossPay() {
        return grossPay;
    }
}