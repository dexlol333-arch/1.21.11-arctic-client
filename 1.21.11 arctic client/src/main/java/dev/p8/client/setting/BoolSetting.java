package dev.p8.client.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.function.BooleanSupplier;

public final class BoolSetting extends Setting<Boolean> {
    public BoolSetting(String name, boolean defaultValue) {
        super(name, defaultValue);
    }

    public boolean on() { return value; }

    public void toggle() { value = !value; }

    @Override
    public JsonElement toJson() { return new JsonPrimitive(value); }

    @Override
    public boolean fromJson(JsonElement element) {
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) return false;
        value = element.getAsBoolean();
        return true;
    }

    @Override
    public String displayValue() { return value ? "On" : "Off"; }

    @Override
    public BoolSetting visibleWhen(BooleanSupplier supplier) {
        super.visibleWhen(supplier);
        return this;
    }
}
