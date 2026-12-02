package dev.p8.client.input;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Key codes are GLFW key codes. Mouse buttons are stored as MOUSE_BASE - button so they never collide.
 */
public final class Keys {
    public static final int NONE = GLFW.GLFW_KEY_UNKNOWN; // -1
    public static final int MOUSE_BASE = -100;

    private static final Map<Integer, String> NAMES = new HashMap<>();
    private static final Map<String, Integer> BY_NAME = new HashMap<>();

    static {
        name(GLFW.GLFW_KEY_RIGHT_SHIFT, "RSHIFT");
        name(GLFW.GLFW_KEY_LEFT_SHIFT, "LSHIFT");
        name(GLFW.GLFW_KEY_RIGHT_CONTROL, "RCTRL");
        name(GLFW.GLFW_KEY_LEFT_CONTROL, "LCTRL");
        name(GLFW.GLFW_KEY_RIGHT_ALT, "RALT");
        name(GLFW.GLFW_KEY_LEFT_ALT, "LALT");
        name(GLFW.GLFW_KEY_TAB, "TAB");
        name(GLFW.GLFW_KEY_CAPS_LOCK, "CAPS");
        name(GLFW.GLFW_KEY_SPACE, "SPACE");
        name(GLFW.GLFW_KEY_ENTER, "ENTER");
        name(GLFW.GLFW_KEY_BACKSPACE, "BACKSPACE");
        name(GLFW.GLFW_KEY_INSERT, "INSERT");
        name(GLFW.GLFW_KEY_DELETE, "DELETE");
        name(GLFW.GLFW_KEY_HOME, "HOME");
        name(GLFW.GLFW_KEY_END, "END");
        name(GLFW.GLFW_KEY_PAGE_UP, "PGUP");
        name(GLFW.GLFW_KEY_PAGE_DOWN, "PGDN");
        name(GLFW.GLFW_KEY_UP, "UP");
        name(GLFW.GLFW_KEY_DOWN, "DOWN");
        name(GLFW.GLFW_KEY_LEFT, "LEFT");
        name(GLFW.GLFW_KEY_RIGHT, "RIGHT");
        name(GLFW.GLFW_KEY_GRAVE_ACCENT, "GRAVE");
        for (int i = 0; i < 25; i++) name(GLFW.GLFW_KEY_F1 + i, "F" + (i + 1));
        for (char c = 'A'; c <= 'Z'; c++) name(GLFW.GLFW_KEY_A + (c - 'A'), String.valueOf(c));
        for (char c = '0'; c <= '9'; c++) name(GLFW.GLFW_KEY_0 + (c - '0'), String.valueOf(c));
        for (int i = 0; i <= 9; i++) name(GLFW.GLFW_KEY_KP_0 + i, "NUM" + i);
        for (int b = 0; b < 8; b++) name(MOUSE_BASE - b, "MOUSE" + (b + 1));
    }

    private static void name(int code, String n) {
        NAMES.put(code, n);
        BY_NAME.put(n, code);
    }

    private Keys() { }

    public static String name(int code) {
        if (code == NONE) return "None";
        String n = NAMES.get(code);
        if (n != null) return n;
        if (code >= 0) {
            String glfw = GLFW.glfwGetKeyName(code, 0);
            if (glfw != null) return glfw.toUpperCase(Locale.ROOT);
        }
        return "KEY" + code;
    }

    /** Returns NONE for unknown names, including "none". */
    public static int parse(String raw) {
        if (raw == null) return NONE;
        String s = raw.trim().toUpperCase(Locale.ROOT);
        Integer code = BY_NAME.get(s);
        return code == null ? NONE : code;
    }

    public static boolean isDown(int code) {
        if (code == NONE) return false;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.getWindow() == null) return false;
        if (code <= MOUSE_BASE) {
            int button = MOUSE_BASE - code;
            return GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), button) == GLFW.GLFW_PRESS;
        }
        return InputUtil.isKeyPressed(mc.getWindow(), code);
    }
}
