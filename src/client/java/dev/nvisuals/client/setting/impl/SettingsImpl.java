package dev.nvisuals.client.setting.impl;

import dev.nvisuals.client.setting.Setting;
import java.awt.Color;
import java.util.Arrays;
import java.util.List;

public class SettingsImpl {
    public static class BoolSetting extends Setting<Boolean> {
        public BoolSetting(String name, boolean defaultValue) { super(name, defaultValue); }
        public void toggle() { this.value = !this.value; }
    }

    public static class NumberSetting extends Setting<Double> {
        private final double min, max, step;
        public NumberSetting(String name, double defaultValue, double min, double max, double step) {
            super(name, defaultValue);
            this.min = min; this.max = max; this.step = step;
        }
        @Override
        public void setValue(Double val) {
            double clamped = Math.max(min, Math.min(max, val));
            this.value = Math.round(clamped / step) * step;
        }
        public double getMin() { return min; }
        public double getMax() { return max; }
        public float getFloat() { return value.floatValue(); }
        public int getInt() { return value.intValue(); }
    }

    public static class ModeSetting extends Setting<String> {
        private final List<String> modes;
        private int index;
        public ModeSetting(String name, String defaultMode, String... modes) {
            super(name, defaultMode);
            this.modes = Arrays.asList(modes);
            this.index = Math.max(0, this.modes.indexOf(defaultMode));
        }
        public void cycle() {
            index = (index + 1) % modes.size();
            value = modes.get(index);
        }
        public boolean is(String mode) { return value.equalsIgnoreCase(mode); }
    }

    public static class ColorSetting extends Setting<Integer> {
        private boolean rainbow = false;
        public ColorSetting(String name, Color defaultColor) { super(name, defaultColor.getRGB()); }
        public int getColor() {
            if (rainbow) {
                float hue = (System.currentTimeMillis() % 4000L) / 4000.0f;
                return Color.HSBtoRGB(hue, 0.8f, 1.0f);
            }
            return value;
        }
        public Color getAwtColor() { return new Color(getColor(), true); }
        public boolean isRainbow() { return rainbow; }
        public void setRainbow(boolean rainbow) { this.rainbow = rainbow; }
    }
}
