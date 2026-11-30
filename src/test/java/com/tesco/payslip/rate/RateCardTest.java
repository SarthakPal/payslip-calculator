package com.tesco.payslip.rate;

import com.tesco.payslip.model.ContractType;
import com.tesco.payslip.model.Skill;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RateCardTest {

    @Test
    void returnsConfiguredRate() {
        Ratecard card = Ratecard.builder().rate(ContractType.CONTRACT, Skill.DRIVER, "18.00").build();
        assertEquals(new BigDecimal("18.00"), card.getHourlyRate(ContractType.CONTRACT, Skill.DRIVER));
    }

    @Test
    void missingRateThrowsInsteadOfPayingZero() {
        Ratecard card = Ratecard.builder().rate(ContractType.CONTRACT, Skill.DRIVER, "18.00").build();
        assertThrows(IllegalStateException.class, () -> card.getHourlyRate(ContractType.FULL_TIME, Skill.DRIVER));
        assertThrows(IllegalStateException.class, () -> card.getHourlyRate(ContractType.CONTRACT, Skill.BAKERY));
    }

    @Test
    void rejectsZeroOrNegativeRate() {
        assertThrows(IllegalArgumentException.class,
                () -> Ratecard.builder().rate(ContractType.CONTRACT, Skill.DRIVER, "0"));
    }

    @Test
    void rejectsEmptyRatecard() {
        assertThrows(IllegalStateException.class, () -> Ratecard.builder().build());
    }
}