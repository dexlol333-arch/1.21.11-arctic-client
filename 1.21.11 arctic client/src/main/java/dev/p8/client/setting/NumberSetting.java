package dev.p8.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.BooleanSupplier;

import java.util.Locale;

public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name, defaultValue);
        if (!(min < max) || step <= 0) throw new IllegalArgumentException("Bad range for " + name);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public double min() { return min; }
    public double max() { return max; }
    public double step() { return step; }

    public double getD() { return value; }
    public float getF() { return value.floatValue(); }
    public int getI() { return (int) Math.round(value); }

    /** Fraction 0..1 for slider rendering. */
    public double fraction() { return (value - min) / (max - min); }

    public void setFraction(double fraction) {
        set(min + Math.max(0, Math.min(1, fraction)) * (max - min));
    }

    @Override
    protected Double sanitize(Double candidate) {
        if (candidate == null || !Double.isFinite(candidate)) return getDefault();
        double snapped = Math.round((candidate - min) / step) * step + min;
        snapped = Math.max(min, Math.min(max, snapped));
        // Strip floating noise from the snap so configs stay readable.
        return Math.round(snapped * 1_000_000d) / 1_000_000d;
    }

    @Override
    public JsonElement toJson() { return new JsonPrimitive(value); }

    @Override
    public boolean fromJson(JsonElement element) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) return false;
        double d = element.getAsDouble();
        if (!Double.isFinite(d)) return false;
        set(d);
        return true;
    }

    @Override
    public String displayValue() {
        if (step >= 1) return String.valueOf((long) Math.round(value));
        if (step >= 0.1) return String.format(Locale.ROOT, "%.1f", value);
        return String.format(Locale.ROOT, "%.2f", value);
    }

    @Override
    public NumberSetting visibleWhen(BooleanSupplier supplier) {
        super.visibleWhen(supplier);
        return this;
    }
}
