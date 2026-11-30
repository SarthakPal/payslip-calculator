package com.tesco.payslip.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShiftTest {

    @Test
    void countsMinutesForNormalShift() {
        Shift shift = new Shift(LocalDateTime.of(2026, 11, 3, 6, 0), LocalDateTime.of(2026, 11, 3, 10, 30), Skill.BAKERY);
        assertEquals(270L, shift.getWorkedMinutes());
    }

    @Test
    void countsMinutesForOvernightShift() {
        Shift shift = new Shift(LocalDateTime.of(2026, 11, 4, 22, 0), LocalDateTime.of(2026, 11, 5, 4, 0), Skill.DRIVER);
        assertEquals(360L, shift.getWorkedMinutes());
    }

    @Test
    void rejectsEndBeforeStart() {
        assertThrows(IllegalArgumentException.class, () -> new Shift(
                LocalDateTime.of(2026, 11, 3, 10, 0), LocalDateTime.of(2026, 11, 3, 9, 0), Skill.DRIVER));
    }
}