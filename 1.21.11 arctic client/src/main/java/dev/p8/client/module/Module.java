package dev.p8.client.module;

import dev.p8.client.P8Client;
import dev.p8.client.input.Keys;
import dev.p8.client.setting.Setting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    private boolean enabled;
    private int key = Keys.NONE;
    /** Hidden from the HUD ArrayList (HUD modules, ClickGUI). */
    private final boolean hiddenFromList;

    protected Module(String name, Category category) {
        this(name, category, category == Category.HUD || category == Category.CLIENT);
    }

    protected Module(String name, Category category, boolean hiddenFromList) {
        this.name = name;
        this.category = category;
        this.hiddenFromList = hiddenFromList;
    }

    protected <S extends Setting<?>> S add(S setting) {
        settings.add(setting);
        return setting;
    }

    public final String getName() { return name; }
    public final Category getCategory() { return category; }
    public final List<Setting<?>> getSettings() { return Collections.unmodifiableList(settings); }
    public final boolean isEnabled() { return enabled; }
    public final boolean isHiddenFromList() { return hiddenFromList; }
    public final int getKey() { return key; }
    public final void setKey(int key) { this.key = key; }

    public final void toggle() { setEnabled(!enabled); }

    public final void setEnabled(boolean state) {
        if (state == enabled) return;
        enabled = state;
        try {
            if (state) onEnable(); else onDisable();
        } catch (RuntimeException e) {
            // A failing hook must not leave the module half-on; log and force it off.
            P8Client.LOG.error("Module {} failed during {}", name, state ? "enable" : "disable", e);
            if (state) {
                enabled = false;
                try { onDisable(); } catch (RuntimeException ignored) { }
            }
        }
    }

    /** True when a world and player exist; most modules no-op otherwise. */
    protected static boolean inGame() {
        return mc.player != null && mc.world != null && mc.interactionManager != null;
    }

    protected void onEnable() { }
    protected void onDisable() { }

    /** Game is closing: restore vanilla state but keep the saved enabled flag. */
    public void onShutdown() {
        try { onDisable(); } catch (RuntimeException e) { P8Client.LOG.error("Module {} failed on shutdown", name, e); }
    }

    /** Client tick (END_CLIENT_TICK), only called while enabled. */
    public void onTick() { }

    /** Every frame from the HUD layer, only called while enabled. */
    public void onRender2D(DrawContext context, RenderTickCounter tickCounter) { }

    /** Called right before the local player attacks an entity through ClientPlayerInteractionManager. */
    public void onAttack(Entity target) { }

    /** Short suffix shown in the ArrayList (e.g. "85%"). */
    public String getSuffix() { return null; }
}
