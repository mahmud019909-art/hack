package com.blockforge.client.setting;

import java.util.Arrays;
import java.util.List;

public abstract class Setting<T> {
    private final String id;
    private final String name;
    protected T value;

    protected Setting(String id, String name, T defaultValue) {
        this.id = id;
        this.name = name;
        this.value = defaultValue;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; }

    public static class BooleanSetting extends Setting<Boolean> {
        public BooleanSetting(String id, String name, boolean defaultValue) {
            super(id, name, defaultValue);
        }
        public void toggle() { setValue(!getValue()); }
    }

    public static class NumberSetting extends Setting<Double> {
        private final double min;
        private final double max;
        private final double step;

        public NumberSetting(String id, String name, double defaultValue, double min, double max, double step) {
            super(id, name, defaultValue);
            this.min = min;
            this.max = max;
            this.step = step;
        }

        @Override
        public void setValue(Double value) {
            double clamped = Math.max(min, Math.min(max, value));
            double snapped = Math.round(clamped / step) * step;
            super.setValue(Math.round(snapped * 1000.0) / 1000.0);
        }

        public double getMin() { return min; }
        public double getMax() { return max; }
        public double getStep() { return step; }
    }

    public static class ModeSetting extends Setting<String> {
        private final List<String> modes;

        public ModeSetting(String id, String name, String defaultMode, String... modes) {
            super(id, name, defaultMode);
            this.modes = Arrays.asList(modes);
        }

        public void cycle() {
            int nextIdx = (modes.indexOf(getValue()) + 1) % modes.size();
            setValue(modes.get(nextIdx));
        }

        public List<String> getModes() { return modes; }
    }
}