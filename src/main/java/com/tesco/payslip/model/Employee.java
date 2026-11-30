package com.tesco.payslip.model;

import java.util.Objects;

/**
 * An employee and their contract type.
 */
public final class Employee {

    private final String employeeId;
    private final String name;
    private final ContractType contractType;

    public Employee(String employeeId, String name, ContractType contractType) {
        if (employeeId == null || employeeId.isBlank()) {
            throw new IllegalArgumentException("employeeId must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        this.employeeId = employeeId.trim();
        this.name = name.trim();
        this.contractType = Objects.requireNonNull(contractType, "contractType");
    }

    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public ContractType getContractType() {
        return contractType;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Employee)) {
            return false;
        }
        return employeeId.equals(((Employee) o).employeeId);
    }

    @Override
    public int hashCode() {
        return employeeId.hashCode();
    }

    @Override
    public String toString() {
        return "Employee{id='" + employeeId + "', name='" + name + "', contract=" + contractType + "}";
    }
}