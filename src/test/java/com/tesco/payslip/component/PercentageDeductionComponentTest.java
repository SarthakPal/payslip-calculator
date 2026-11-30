package com.tesco.payslip.component;

import com.tesco.payslip.model.ContractType;
import com.tesco.payslip.model.Employee;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PercentageDeductionComponentTest {

    private final PercentageDeductionComponent pension =
            new PercentageDeductionComponent("Pension", "5", EnumSet.of(ContractType.FULL_TIME));

    @Test
    void takesPercentageOfGross() {
        PayContext ctx = new PayContext(new Employee("E1", "Asha", ContractType.FULL_TIME), List.of(), new BigDecimal("314.00"));
        assertEquals(new BigDecimal("15.70"), pension.calculate(ctx).get().getAmount());
    }

    @Test
    void skippedForIneligibleContract() {
        PayContext ctx = new PayContext(new Employee("E2", "Ravi", ContractType.CONTRACT), List.of(), new BigDecimal("314.00"));
        assertTrue(pension.calculate(ctx).isEmpty());
    }

    @Test
    void rejectsPercentageOver100() {
        assertThrows(IllegalArgumentException.class,
                () -> new PercentageDeductionComponent("Bad", "101", EnumSet.of(ContractType.FULL_TIME)));
    }
}