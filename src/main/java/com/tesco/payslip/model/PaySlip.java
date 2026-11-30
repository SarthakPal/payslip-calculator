package com.tesco.payslip.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Final payslip: every earning and deduction line, plus the totals.
 * net = gross - totalDeductions
 */
public final class PaySlip {

    private final Employee employee;
    private final List<PayLine> earnings;
    private final List<PayLine> deductions;
    private final BigDecimal grossPay;
    private final BigDecimal totalDeductions;
    private final BigDecimal netPay;

    public PaySlip(Employee employee, List<PayLine> earnings, List<PayLine> deductions) {
        this.employee = Objects.requireNonNull(employee, "employee");
        this.earnings = List.copyOf(earnings);
        this.deductions = List.copyOf(deductions);
        this.grossPay = sum(this.earnings);
        this.totalDeductions = sum(this.deductions);
        this.netPay = grossPay.subtract(totalDeductions);
    }

    private static BigDecimal sum(List<PayLine> lines) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (PayLine line : lines) {
            total = total.add(line.getAmount());
        }
        return total;
    }

    public Employee getEmployee() {
        return employee;
    }

    public List<PayLine> getEarnings() {
        return earnings;
    }

    public List<PayLine> getDeductions() {
        return deductions;
    }

    public BigDecimal getGrossPay() {
        return grossPay;
    }

    public BigDecimal getTotalDeductions() {
        return totalDeductions;
    }

    public BigDecimal getNetPay() {
        return netPay;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Payslip for ").append(employee.getName())
                .append(" (").append(employee.getContractType()).append(")\n");
        sb.append("  Earnings:\n");
        earnings.forEach(l -> sb.append("    ").append(l).append('\n'));
        sb.append("  Gross pay: ").append(grossPay).append('\n');
        sb.append("  Deductions:\n");
        deductions.forEach(l -> sb.append("    ").append(l).append('\n'));
        sb.append("  Total deductions: ").append(totalDeductions).append('\n');
        sb.append("  NET PAY: ").append(netPay);
        return sb.toString();
    }
}