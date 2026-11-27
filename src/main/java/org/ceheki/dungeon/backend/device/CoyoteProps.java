package org.ceheki.dungeon.backend.device;

public record CoyoteProps(
        Double power,
        Double version,
        Double label,
        Integer intensityA,
        Integer intensityB,
        String connectState,
        Integer channelAStatus,
        Integer channelBStatus,
        String updateValue) {}
