package dev.p8.client.module.client;

import dev.p8.client.gui.ClickGuiScreen;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import org.lwjgl.glfw.GLFW;

/** Opening the GUI is the "enable" action; the module turns itself back off immediately. */
public final class ClickGuiModule extends Module {
    private final BoolSetting blur = add(new BoolSetting("Darken", true));

    public ClickGuiModule() {
        super("ClickGUI", Category.CLIENT);
        setKey(GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    public boolean darken() { return blur.on(); }

    @Override
    protected void onEnable() {
        if (mc.currentScreen == null && mc.player != null) mc.setScreen(new ClickGuiScreen());
        setEnabled(false);
    }
}
