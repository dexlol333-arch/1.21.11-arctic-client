package dev.p8.client.command;

import dev.p8.client.config.ConfigManager;
import dev.p8.client.input.Keys;
import dev.p8.client.module.Module;
import dev.p8.client.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Locale;

/** Chat commands with prefix "." — these never reach the server. */
public final class CommandManager {
    public static final String PREFIX = ".";

    private final ModuleManager modules;
    private final ConfigManager config;

    public CommandManager(ModuleManager modules, ConfigManager config) {
        this.modules = modules;
        this.config = config;
    }

    /** @return true when the message was a client command and must not be sent. */
    public boolean tryHandle(String message) {
        if (!message.startsWith(PREFIX) || message.length() == PREFIX.length()) return false;
        String[] args = message.substring(PREFIX.length()).trim().split("\\s+");
        String cmd = args[0].toLowerCase(Locale.ROOT);
        switch (cmd) {
            case "t", "toggle" -> toggle(args);
            case "bind" -> bind(args);
            case "config", "cfg" -> config(args);
            case "help" -> help();
            default -> {
                // Not ours: let messages like "..." or ".gg" through to the server.
                return false;
            }
        }
        return true;
    }

    private void toggle(String[] a) {
        if (a.length < 2) { err("Usage: .toggle <module>"); return; }
        Module m = modules.byName(a[1]);
        if (m == null) { err("No module " + a[1]); return; }
        m.toggle();
        info(m.getName() + (m.isEnabled() ? " enabled" : " disabled"));
    }

    private void bind(String[] a) {
        if (a.length < 3) { err("Usage: .bind <module> <key|none>"); return; }
        Module m = modules.byName(a[1]);
        if (m == null) { err("No module " + a[1]); return; }
        int key = Keys.parse(a[2]);
        if (key == Keys.NONE && !a[2].equalsIgnoreCase("none")) { err("Unknown key " + a[2] + " (e.g. R, F4, RSHIFT, MOUSE4)"); return; }
        m.setKey(key);
        info(m.getName() + " bound to " + Keys.name(key));
    }

    private void config(String[] a) {
        if (a.length < 2 || a[1].equalsIgnoreCase("list")) {
            info("Profiles: " + String.join(", ", config.list()) + " (active: " + config.activeName() + ")");
            return;
        }
        if (a.length < 3) { err("Usage: .config <list|save|load> <name>"); return; }
        String name = a[2];
        String error = switch (a[1].toLowerCase(Locale.ROOT)) {
            case "save" -> config.save(name);
            case "load" -> config.load(name);
            default -> "Usage: .config <list|save|load> <name>";
        };
        if (error != null) { err(error); return; }
        info((a[1].equalsIgnoreCase("save") ? "Saved " : "Loaded ") + name);
        for (String w : config.lastWarnings()) err(w);
    }

    private void help() {
        info(".toggle <module> | .bind <module> <key|none> | .config <list|save|load> <name>");
    }

    public static void info(String s) { send(Text.literal("[P8] ").formatted(Formatting.AQUA).append(Text.literal(s).formatted(Formatting.GRAY))); }
    public static void err(String s) { send(Text.literal("[P8] ").formatted(Formatting.AQUA).append(Text.literal(s).formatted(Formatting.RED))); }

    private static void send(Text t) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.inGameHud != null) mc.inGameHud.getChatHud().addMessage(t);
    }
}
