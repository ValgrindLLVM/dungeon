package org.ceheki.dungeon.backend.device;

import org.jetbrains.annotations.NotNull;

public record CoyoteSlotState(
        MarkLight markLight, Boolean hasDevice, ChannelState channelA, ChannelState channelB) {
    @Override
    public @NotNull String toString() {
        return String.format(
                "Ch. A Limit: %d | Ch. B Limit: %d",
                channelA.intensityMax(), channelB.intensityMax());
    }
}
