package dev.p8.client.module;

import dev.p8.client.P8Client;
import dev.p8.client.input.Keys;
import dev.p8.client.module.combat.*;
import dev.p8.client.module.client.AntiRubberband;
import dev.p8.client.module.client.ClickGuiModule;
import dev.p8.client.module.hud.*;
import dev.p8.client.module.movement.*;
import dev.p8.client.module.utility.*;
import dev.p8.client.module.visual.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;

import java.util.*;

public final class ModuleManager {
    private final List<Module> modules = new ArrayList<>();
    private final Map<Class<? extends Module>, Module> byClass = new HashMap<>();
    private final Map<Integer, Boolean> lastKeyState = new HashMap<>();

    public void init() {
        // Order inside a category is the order shown in the ClickGUI.
        register(new AutoClicker());
        register(new AimAssist());
        register(new Reach());
        register(new Hitboxes());
        register(new Velocity());

        register(new Sprint());
        register(new WTap());
        register(new Scaffold());
        register(new BridgeAssist());

        register(new FastPlace());
        register(new BlockHit());

        register(new Fullbright());
        register(new Esp());
        register(new Nametags());
        register(new Crosshair());

        register(new ArrayListHud());
        register(new InfoHud());
        register(new ArmorHud());
        register(new PotionsHud());
        register(new TargetHud());

        register(new ClickGuiModule());
        register(new AntiRubberband());
    }

    private void register(Module module) {
        for (Module m : modules) {
            if (m.getName().equalsIgnoreCase(module.getName())) {
                throw new IllegalStateException("Duplicate module name " + module.getName());
            }
        }
        modules.add(module);
        byClass.put(module.getClass(), module);
    }

    public List<Module> all() { return Collections.unmodifiableList(modules); }

    public List<Module> byCategory(Category category) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.getCategory() == category) out.add(m);
        return out;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> type) {
        Module m = byClass.get(type);
        if (m == null) throw new IllegalStateException("Module not registered: " + type.getSimpleName());
        return (T) m;
    }

    public Module byName(String name) {
        for (Module m : modules) if (m.getName().equalsIgnoreCase(name)) return m;
        return null;
    }

    public void onTick(MinecraftClient mc) {
        pollKeybinds(mc);
        for (Module m : modules) {
            if (!m.isEnabled()) continue;
            try {
                m.onTick();
            } catch (RuntimeException e) {
                P8Client.LOG.error("Module {} threw in onTick; disabling it", m.getName(), e);
                m.setEnabled(false);
            }
        }
    }

    public void onRender2D(DrawContext context, RenderTickCounter tickCounter) {
        for (Module m : modules) {
            if (!m.isEnabled()) continue;
            try {
                m.onRender2D(context, tickCounter);
            } catch (RuntimeException e) {
                P8Client.LOG.error("Module {} threw in onRender2D; disabling it", m.getName(), e);
                m.setEnabled(false);
            }
        }
    }

    public void onAttack(Entity target) {
        for (Module m : modules) {
            if (!m.isEnabled()) continue;
            try {
                m.onAttack(target);
            } catch (RuntimeException e) {
                P8Client.LOG.error("Module {} threw in onAttack", m.getName(), e);
            }
        }
    }

    /**
     * Edge-detected toggle keys, polled each tick. Only active with no screen open so typing in
     * chat or the GUI never toggles modules. A tap shorter than one tick (50 ms) can be missed.
     */
    private void pollKeybinds(MinecraftClient mc) {
        boolean allowed = mc.currentScreen == null && mc.isWindowFocused();
        Map<Integer, Boolean> now = new HashMap<>();
        for (Module m : modules) {
            int key = m.getKey();
            if (key != Keys.NONE && !now.containsKey(key)) now.put(key, allowed && Keys.isDown(key));
        }
        for (Module m : modules) {
            int key = m.getKey();
            if (key == Keys.NONE) continue;
            boolean down = now.get(key);
            boolean was = lastKeyState.getOrDefault(key, false);
            if (down && !was) m.toggle();
        }
        lastKeyState.clear();
        lastKeyState.putAll(now);
    }
}
