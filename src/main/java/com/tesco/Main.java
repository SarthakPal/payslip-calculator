package com.tesco.payslip;

import com.tesco.payslip.component.BasePayComponent;
import com.tesco.payslip.component.FixedAllowanceComponent;
import com.tesco.payslip.component.PercentageDeductionComponent;
import com.tesco.payslip.model.ContractType;
import com.tesco.payslip.model.Employee;
import com.tesco.payslip.model.Shift;
import com.tesco.payslip.model.Skill;
import com.tesco.payslip.rate.Ratecard;
import com.tesco.payslip.service.PayslipCalculator;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;

/**
 * Demo: one FULL_TIME and one CONTRACT employee working the same shifts.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Ratecard rateCard = Ratecard.builder()
                .rate(ContractType.FULL_TIME, Skill.DRIVER, "15.00")
                .rate(ContractType.FULL_TIME, Skill.BAKERY, "12.00")
                .rate(ContractType.CONTRACT, Skill.DRIVER, "18.00")
                .rate(ContractType.CONTRACT, Skill.BAKERY, "14.50")
                .build();

        PayslipCalculator calculator = new PayslipCalculator(List.of(
                new BasePayComponent(rateCard),
                new FixedAllowanceComponent("Travel allowance", "50.00", EnumSet.of(ContractType.FULL_TIME)),
                new PercentageDeductionComponent("Pension", "5", EnumSet.of(ContractType.FULL_TIME)),
                new PercentageDeductionComponent("Income tax", "20", EnumSet.allOf(ContractType.class))
        ));

        List<Shift> shifts = List.of(
                new Shift(LocalDateTime.of(2026, 11, 2, 9, 0), LocalDateTime.of(2026, 11, 2, 17, 0), Skill.DRIVER),
                new Shift(LocalDateTime.of(2026, 11, 3, 6, 0), LocalDateTime.of(2026, 11, 3, 10, 30), Skill.BAKERY),
                new Shift(LocalDateTime.of(2026, 11, 4, 22, 0), LocalDateTime.of(2026, 11, 5, 4, 0), Skill.DRIVER)
        );

        System.out.println(calculator.calculate(new Employee("E1", "Asha", ContractType.FULL_TIME), shifts));
        System.out.println();
        System.out.println(calculator.calculate(new Employee("E2", "Ravi", ContractType.CONTRACT), shifts));
    }
}