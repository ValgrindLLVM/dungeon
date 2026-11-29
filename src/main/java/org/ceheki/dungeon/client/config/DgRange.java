package org.ceheki.dungeon.client.config;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.network.chat.Component;

public class DgRange {
    public Integer min;
    public Integer max;

    public DgRange() {
        this(0, 0);
    }

    public DgRange(Integer min, Integer max) {
        this.min = min;
        this.max = max;
    }

    public boolean isDisabled() {
        return max == 0 || max < min;
    }

    public double normalize(double d) {
        if (this.isDisabled()) return 0;
        return (this.min + (this.max - this.min) * d) / 100.0;
    }

    public void addToGridLayout(Component component, GridLayout layout, int row) {
        layout.addChild(new DgRangeSlider(component, this, true), row, 0);
        layout.addChild(new DgRangeSlider(component, this, false), row, 1);
    }

    private static final class DgRangeSlider extends AbstractSliderButton {
        public DgRange range;
        public boolean isMin;
        public Component baseComponent;

        public static Component makeComponent(boolean isMin, Component base, double value) {
            return Component.translatable(
                            isMin ? "dungeon.settings.range.min" : "dungeon.settings.range.max")
                    .append(base)
                    .append(String.format(" %d%%", (int) (value * 100)));
        }

        public DgRangeSlider(Component component, DgRange range, boolean isMin) {
            super(
                    0,
                    0,
                    150,
                    20,
                    makeComponent(isMin, component, (isMin ? range.min : range.max) / 100.0),
                    (isMin ? range.min : range.max) / 100.0);
            this.range = range;
            this.isMin = isMin;
            this.baseComponent = component;
        }

        @Override
        protected void updateMessage() {
            this.setMessage(makeComponent(this.isMin, this.baseComponent, this.value));
        }

        @Override
        protected void applyValue() {
            if (this.isMin) this.range.min = (int) (this.value * 100);
            else this.range.max = (int) (this.value * 100);
        }
    }
}
