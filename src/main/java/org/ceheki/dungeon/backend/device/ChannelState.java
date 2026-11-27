package org.ceheki.dungeon.backend.device;

public record ChannelState(
        Boolean isMuted, Integer warmUpScale, Integer intensityMax, ComfortLimit comfortLimit) {}
