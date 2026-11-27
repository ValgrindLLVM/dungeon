package org.ceheki.dungeon.backend.device;

public record ComfortLimit(
        ComfortLimitMode mode,
        Double comfortMax,
        Double absoluteMax,
        Boolean overheat,
        Double overheatPercent,
        Boolean autoIncr,
        Double autoIncrMax,
        Integer autoIncrScope,
        Double totalIncr) {}
