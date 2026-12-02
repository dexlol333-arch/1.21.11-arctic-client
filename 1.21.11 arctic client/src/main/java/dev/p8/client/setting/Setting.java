package dev.p8.client.setting;

import com.google.gson.JsonElement;

import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
    private final String name;
    private final T defaultValue;
    protected T value;
    private BooleanSupplier visibility = () -> true;

    protected Setting(String name, T defaultValue) {
        this.name = name;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String getName() { return name; }
    public T get() { return value; }
    public T getDefault() { return defaultValue; }

    public void set(T newValue) { this.value = sanitize(newValue); }

    public void reset() { this.value = defaultValue; }

    public boolean isVisible() { return visibility.getAsBoolean(); }

    /** Subclasses override with a covariant return so chained construction keeps the concrete type. */
    public Setting<T> visibleWhen(BooleanSupplier supplier) {
        this.visibility = supplier;
        return this;
    }

    protected T sanitize(T candidate) { return candidate == null ? defaultValue : candidate; }

    public abstract JsonElement toJson();

    /** Returns false when the stored element could not be applied, so the caller can report it. */
    public abstract boolean fromJson(JsonElement element);

    public abstract String displayValue();
}
