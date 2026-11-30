package com.tesco.payslip.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * One worked shift: when it started, when it ended, and which skill was used.
 * Using start/end times (not just "hours") also handles overnight shifts correctly.
 */
public final class Shift {

    private final LocalDateTime start;
    private final LocalDateTime end;
    private final Skill skill;

    public Shift(LocalDateTime start, LocalDateTime end, Skill skill) {
        this.start = Objects.requireNonNull(start, "start");
        this.end = Objects.requireNonNull(end, "end");
        this.skill = Objects.requireNonNull(skill, "skill");
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("Shift end must be after start: " + start + " -> " + end);
        }
    }

    /** Worked time in whole minutes. Minutes avoid rounding errors that "7.33 hours" would cause. */
    public long getWorkedMinutes() {
        return Duration.between(start, end).toMinutes();
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public Skill getSkill() {
        return skill;
    }

    @Override
    public String toString() {
        return "Shift{" + skill + ", " + start + " -> " + end + "}";
    }
}