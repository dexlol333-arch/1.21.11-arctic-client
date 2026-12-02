package dev.p8.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.BooleanSupplier;

import java.util.List;

public final class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String defaultValue, String... modes) {
        super(name, defaultValue);
        this.modes = List.of(modes);
        if (!this.modes.contains(defaultValue)) throw new IllegalArgumentException("Default not in modes: " + name);
    }

    public List<String> modes() { return modes; }

    public boolean is(String mode) { return value.equals(mode); }

    public void cycle(boolean forward) {
        int i = modes.indexOf(value);
        int n = modes.size();
        value = modes.get(Math.floorMod(i + (forward ? 1 : -1), n));
    }

    @Override
    protected String sanitize(String candidate) {
        return candidate != null && modes.contains(candidate) ? candidate : getDefault();
    }

    @Override
    public JsonElement toJson() { return new JsonPrimitive(value); }

    @Override
    public boolean fromJson(JsonElement element) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) return false;
        String s = element.getAsString();
        if (!modes.contains(s)) return false;
        value = s;
        return true;
    }

    @Override
    public String displayValue() { return value; }

    @Override
    public ModeSetting visibleWhen(BooleanSupplier supplier) {
        super.visibleWhen(supplier);
        return this;
    }
}
