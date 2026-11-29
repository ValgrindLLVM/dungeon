package org.ceheki.dungeon.client.config;

import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.network.chat.Component;

public class DgOtherOptions {
    public static final int ROWS_COUNT = 2;

    public Boolean morePunishForVelocity = false;
    public Boolean fasterEnvironmentPunish = false;
    public Boolean lessPunishForAltitude = true;
    public Integer updateInterval = 20;

    public String initialServerIp = null;

    public void addToGridLayout(GridLayout layout, int startRow) {
        layout.addChild(
                CycleButton.onOffBuilder(this.morePunishForVelocity)
                        .withTooltip(
                                v ->
                                        Tooltip.create(
                                                Component.translatable(
                                                        "dungeon.settings.other.morePunishForVelocity.tooltip")))
                        .create(
                                Component.translatable(
                                        "dungeon.settings.other.morePunishForVelocity"),
                                (_, v) -> this.morePunishForVelocity = v),
                startRow,
                0);

        layout.addChild(
                CycleButton.onOffBuilder(this.fasterEnvironmentPunish)
                        .create(
                                Component.translatable(
                                        "dungeon.settings.other.fasterEnvironmentPunish"),
                                (_, v) -> this.fasterEnvironmentPunish = v),
                startRow,
                1);

        layout.addChild(
                CycleButton.onOffBuilder(this.lessPunishForAltitude)
                        .withTooltip(
                                v ->
                                        Tooltip.create(
                                                Component.translatable(
                                                        "dungeon.settings.other.lessPunishForAltitude.tooltip")))
                        .create(
                                Component.translatable(
                                        "dungeon.settings.other.lessPunishForAltitude"),
                                (_, v) -> this.lessPunishForAltitude = v),
                startRow + 1,
                0);

        layout.addChild(
                CycleButton.<Integer>builder(
                                v ->
                                        Component.translatable(
                                                "dungeon.settings.other.updateInterval.value", v),
                                this.updateInterval)
                        .withValues(5, 10, 20)
                        .create(
                                Component.translatable("dungeon.settings.other.updateInterval"),
                                (_, v) -> this.updateInterval = v),
                startRow + 1,
                1);
    }
}
