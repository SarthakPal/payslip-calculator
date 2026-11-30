package com.tesco.payslip.service;

import com.tesco.payslip.component.BasePayComponent;
import com.tesco.payslip.component.FixedAllowanceComponent;
import com.tesco.payslip.component.PayComponent;
import com.tesco.payslip.component.PayComponentType;
import com.tesco.payslip.component.PayContext;
import com.tesco.payslip.component.PercentageDeductionComponent;
import com.tesco.payslip.model.ContractType;
import com.tesco.payslip.model.Employee;
import com.tesco.payslip.model.PayLine;
import com.tesco.payslip.model.PaySlip;
import com.tesco.payslip.model.Shift;
import com.tesco.payslip.model.Skill;
import com.tesco.payslip.rate.RateCard;
import com.tesco.payslip.rate.Ratecard;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PayslipCalculatorTest {

    private final Ratecard rateCard = Ratecard.builder()
            .rate(ContractType.FULL_TIME, Skill.DRIVER, "15.00")
            .rate(ContractType.FULL_TIME, Skill.BAKERY, "12.00")
            .rate(ContractType.CONTRACT, Skill.DRIVER, "18.00")
            .rate(ContractType.CONTRACT, Skill.BAKERY, "14.50")
            .build();

    private final PayslipCalculator calculator = new PayslipCalculator(List.of(
            new BasePayComponent(rateCard),
            new FixedAllowanceComponent("Travel allowance", "50.00", EnumSet.of(ContractType.FULL_TIME)),
            new PercentageDeductionComponent("Pension", "5", EnumSet.of(ContractType.FULL_TIME)),
            new PercentageDeductionComponent("Income tax", "20", EnumSet.allOf(ContractType.class))
    ));

    // 8h DRIVER + 4.5h BAKERY + 6h overnight DRIVER
    private final List<Shift> shifts = List.of(
            new Shift(LocalDateTime.of(2026, 11, 2, 9, 0), LocalDateTime.of(2026, 11, 2, 17, 0), Skill.DRIVER),
            new Shift(LocalDateTime.of(2026, 11, 3, 6, 0), LocalDateTime.of(2026, 11, 3, 10, 30), Skill.BAKERY),
            new Shift(LocalDateTime.of(2026, 11, 4, 22, 0), LocalDateTime.of(2026, 11, 5, 4, 0), Skill.DRIVER)
    );

    @Test
    void fullTimePayslip() {
        // base = 14h x 15 + 4.5h x 12 = 210 + 54 = 264; + 50 allowance = 314 gross
        // pension 5% = 15.70, tax 20% = 62.80 -> deductions 78.50 -> net 235.50
        PaySlip p = calculator.calculate(new Employee("E1", "Asha", ContractType.FULL_TIME), shifts);
        assertEquals(new BigDecimal("314.00"), p.getGrossPay());
        assertEquals(new BigDecimal("78.50"), p.getTotalDeductions());
        assertEquals(new BigDecimal("235.50"), p.getNetPay());
    }

    @Test
    void contractPayslipUsesContractRatesAndSkipsFullTimeOnlyComponents() {
        // base = 14h x 18 + 4.5h x 14.50 = 252 + 65.25 = 317.25; no allowance, no pension
        // tax 20% = 63.45 -> net 253.80
        PaySlip p = calculator.calculate(new Employee("E2", "Ravi", ContractType.CONTRACT), shifts);
        assertEquals(new BigDecimal("317.25"), p.getGrossPay());
        assertEquals(1, p.getDeductions().size());
        assertEquals(new BigDecimal("253.80"), p.getNetPay());
    }

    @Test
    void newComponentCanBeAddedWithoutChangingCalculator() {
        // A brand-new bonus, written here as an anonymous class: no existing code touched
        PayComponent weekendBonus = new PayComponent() {
            @Override
            public PayComponentType getType() {
                return PayComponentType.EARNING;
            }

            @Override
            public Optional<PayLine> calculate(PayContext context) {
                return Optional.of(new PayLine("Festive bonus", new BigDecimal("100")));
            }
        };
        PayslipCalculator withBonus = new PayslipCalculator(List.of(new BasePayComponent(rateCard), weekendBonus));
        PaySlip p = withBonus.calculate(new Employee("E2", "Ravi", ContractType.CONTRACT), shifts);
        assertEquals(new BigDecimal("417.25"), p.getGrossPay());
    }

    @Test
    void noShiftsMeansZeroPay() {
        PaySlip p = calculator.calculate(new Employee("E2", "Ravi", ContractType.CONTRACT), List.of());
        assertEquals(new BigDecimal("0.00"), p.getNetPay());
    }

    @Test
    void rejectsEmptyComponentList() {
        assertThrows(IllegalArgumentException.class, () -> new PayslipCalculator(List.of()));
    }
}