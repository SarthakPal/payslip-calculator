package com.tesco.payslip.component;

/**
 * Whether a component adds money to the payslip or takes money away.
 * Earnings are always calculated before deductions, because many deductions
 * (tax, pension) are a percentage of gross pay.
 */
public enum PayComponentType {
    EARNING,
    DEDUCTION
}