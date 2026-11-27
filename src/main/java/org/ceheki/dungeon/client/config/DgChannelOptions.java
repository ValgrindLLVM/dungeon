package org.ceheki.dungeon.client.config;

import java.util.Objects;
import net.minecraft.client.gui.components.AbstractSliderButton;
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
    public Integer noPunishmentIntensity = 0;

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
                Component.literal("Heartbeat range"), layout, startRow + 1);
        this.velocityRange.addToGridLayout(
                Component.literal("Velocity range"), layout, startRow + 2);
        this.damageRange.addToGridLayout(Component.literal("Damage range"), layout, startRow + 3);
        this.environmentRange.addToGridLayout(
                Component.literal("Environment range"), layout, startRow + 4);
        this.altitudeRange.addToGridLayout(
                Component.literal("Altitude range"), layout, startRow + 5);
        layout.addChild(new IdleSlider(this), startRow + 6, 0, 1, 2);
    }

    private static final class HBSlider extends AbstractSliderButton {
        private final DgChannelOptions options;

        public HBSlider(DgChannelOptions options) {
            super(
                    0,
                    0,
                    303,
                    20,
                    Component.literal(
                            String.format("Heartbeat: %d hearts", options.heartbeatStart)),
                    options.heartbeatStart / 20.0);
            this.options = options;
        }

        @Override
        protected void updateMessage() {
            this.setMessage(
                    Component.literal(
                            String.format("Heartbeat: %d hearts", options.heartbeatStart)));
        }

        @Override
        protected void applyValue() {
            options.heartbeatStart = (int) Math.round(this.value * 20.0);
        }
    }

    private static final class IdleSlider extends AbstractSliderButton {
        private final DgChannelOptions options;

        public IdleSlider(DgChannelOptions options) {
            super(
                    0,
                    0,
                    303,
                    20,
                    Component.literal("yo"),
                    options.noPunishmentIntensity == -1
                            ? 0.0
                            : (double) (options.noPunishmentIntensity) / 100.0 + 0.001);
            this.options = options;
            this.updateMessage();
        }

        @Override
        protected void updateMessage() {
            if (options.noPunishmentIntensity != -1)
                this.setMessage(
                        Component.literal(
                                String.format(
                                        "Intensity on idle: %d%%", options.noPunishmentIntensity)));
            else this.setMessage(Component.literal("Intensity on idle: (disabled)"));
        }

        @Override
        protected void applyValue() {
            if (this.value == 0) options.noPunishmentIntensity = -1;
            else options.noPunishmentIntensity = (int) Math.round(this.value * 100.0);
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
