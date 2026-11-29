package org.ceheki.dungeon.client.config;

import java.util.Objects;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.network.chat.Component;
import org.ceheki.dungeon.client.PunishmentSource;

public final class DgChannelOptions {
    public static final int ROWS_COUNT = 7;

    public Integer heartbeatStart;
    public DgRange heartbeatRange;
    public DgRange velocityRange;
    public DgRange damageRange;
    public DgRange environmentRange;
    public DgRange altitudeRange = new DgRange();

    public DgRange getRange(PunishmentSource source) {
        return switch (source) {
            case Damage -> this.damageRange;
            case Environment -> this.environmentRange;
            case Heartbeat -> this.heartbeatRange;
            case Velocity -> this.velocityRange;
            case Altitude -> this.altitudeRange;
        };
    }

    public DgChannelOptions() {
        this(0, new DgRange(0, 0), new DgRange(0, 0), new DgRange(0, 0), new DgRange(0, 0));
    }

    public DgChannelOptions(
            Integer heartbeatStart,
            DgRange heartbeatRange,
            DgRange velocityRange,
            DgRange damageRange,
            DgRange environmentRange) {
        this.heartbeatStart = heartbeatStart;
        this.heartbeatRange = heartbeatRange;
        this.velocityRange = velocityRange;
        this.damageRange = damageRange;
        this.environmentRange = environmentRange;
    }

    public void addToGridLayout(GridLayout layout, int startRow) {
        layout.addChild(new HBSlider(this), startRow, 0, 1, 2);
        this.heartbeatRange.addToGridLayout(
                Component.translatable("dungeon.settings.range.heartbeat"), layout, startRow + 1);
        this.velocityRange.addToGridLayout(
                Component.translatable("dungeon.settings.range.velocity"), layout, startRow + 2);
        this.damageRange.addToGridLayout(
                Component.translatable("dungeon.settings.range.damage"), layout, startRow + 3);
        this.environmentRange.addToGridLayout(
                Component.translatable("dungeon.settings.range.environment"), layout, startRow + 4);
        this.altitudeRange.addToGridLayout(
                Component.translatable("dungeon.settings.range.height"), layout, startRow + 5);
    }

    private static final class HBSlider extends AbstractSliderButton {
        private final DgChannelOptions options;

        private static Component getMessage(Integer heartbeatStart) {
            return heartbeatStart == 0
                    ? Component.translatable("dungeon.settings.heartbeat.disabled")
                    : Component.translatable(
                            "dungeon.settings.heartbeat", heartbeatStart.toString());
        }

        public HBSlider(DgChannelOptions options) {
            super(0, 0, 303, 20, getMessage(options.heartbeatStart), options.heartbeatStart / 20.0);
            this.options = options;
            this.setTooltip(
                    Tooltip.create(Component.translatable("dungeon.settings.heartbeat.tooltip")));
        }

        @Override
        protected void updateMessage() {
            this.setMessage(getMessage(options.heartbeatStart));
        }

        @Override
        protected void applyValue() {
            options.heartbeatStart = (int) Math.round(this.value * 20.0);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (DgChannelOptions) obj;
        return Objects.equals(this.heartbeatStart, that.heartbeatStart)
                && Objects.equals(this.heartbeatRange, that.heartbeatRange)
                && Objects.equals(this.velocityRange, that.velocityRange)
                && Objects.equals(this.damageRange, that.damageRange)
                && Objects.equals(this.environmentRange, that.environmentRange);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                heartbeatStart, heartbeatRange, velocityRange, damageRange, environmentRange);
    }

    @Override
    public String toString() {
        return "DgChannelOptions["
                + "heartbeatStart="
                + heartbeatStart
                + ", "
                + "heartbeatRange="
                + heartbeatRange
                + ", "
                + "velocityRange="
                + velocityRange
                + ", "
                + "damageRange="
                + damageRange
                + ", "
                + "environmentRange="
                + environmentRange
                + ']';
    }
}
