package com.tesco.payslip.rate;

import com.tesco.payslip.model.ContractType;
import com.tesco.payslip.model.Skill;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Hourly rate for every (contract type, skill) pair.
 * Example: FULL_TIME + DRIVER = 15.00 per hour, CONTRACT + DRIVER = 18.00 per hour.
 * Built once with the Builder, then read-only.
 */
public final class Ratecard {

    private final Map<ContractType, Map<Skill, BigDecimal>> rates;

    private Ratecard(Map<ContractType, Map<Skill, BigDecimal>> rates) {
        // Deep copy: copy the outer map AND every inner map, so the builder can't change us later
        Map<ContractType, Map<Skill, BigDecimal>> copy = new EnumMap<>(ContractType.class);
        rates.forEach((contract, bySkill) -> copy.put(contract, Map.copyOf(bySkill)));
        this.rates = Map.copyOf(copy);
    }

    public BigDecimal getHourlyRate(ContractType contractType, Skill skill) {
        Map<Skill, BigDecimal> bySkill = rates.get(contractType);
        BigDecimal rate = (bySkill == null) ? null : bySkill.get(skill);
        if (rate == null) {
            throw new IllegalStateException("No hourly rate configured for " + contractType + " + " + skill);
        }
        return rate;
    }

    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder pattern: lets you add rates one by one in readable code, then build an immutable RateCard.
     */
    public static final class Builder {

        private final Map<ContractType, Map<Skill, BigDecimal>> rates = new EnumMap<>(ContractType.class);

        private Builder() {
        }

        public Builder rate(ContractType contractType, Skill skill, String hourlyRate) {
            Objects.requireNonNull(contractType, "contractType");
            Objects.requireNonNull(skill, "skill");
            BigDecimal value = new BigDecimal(Objects.requireNonNull(hourlyRate, "hourlyRate"));
            if (value.signum() <= 0) {
                throw new IllegalArgumentException("hourlyRate must be positive: " + hourlyRate);
            }
            rates.computeIfAbsent(contractType, c -> new EnumMap<>(Skill.class)).put(skill, value);
            return this;
        }

        public Ratecard build() {
            if (rates.isEmpty()) {
                throw new IllegalStateException("RateCard needs at least one rate");
            }
            return new Ratecard(rates);
        }
    }
}