package dev.p8.client.config;

import com.google.gson.*;
import dev.p8.client.P8Client;
import dev.p8.client.gui.PanelState;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.module.ModuleManager;
import dev.p8.client.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Profiles live in config/p8client/profiles/<name>.json; the active profile name is in active.txt.
 * Malformed files are never deleted: they are moved aside to <name>.json.corrupt-<millis> and reported.
 */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_-]{1,32}");
    private static final int VERSION = 1;

    private final ModuleManager modules;
    private final Path root;
    private final Path profiles;
    private final Path activeFile;
    private final Map<Category, PanelState> panels = new EnumMap<>(Category.class);
    private String active = "default";
    private final List<String> lastWarnings = new ArrayList<>();

    public ConfigManager(ModuleManager modules) {
        this.modules = modules;
        this.root = FabricLoader.getInstance().getConfigDir().resolve(P8Client.ID);
        this.profiles = root.resolve("profiles");
        this.activeFile = root.resolve("active.txt");
        int x = 8;
        for (Category c : Category.values()) {
            panels.put(c, new PanelState(x, 8, true));
            x += 118;
        }
    }

    public static boolean validName(String name) { return name != null && NAME.matcher(name).matches(); }

    public String activeName() { return active; }
    public PanelState panel(Category c) { return panels.get(c); }
    public List<String> lastWarnings() { return List.copyOf(lastWarnings); }

    public List<String> list() {
        List<String> out = new ArrayList<>();
        if (!Files.isDirectory(profiles)) return out;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(profiles, "*.json")) {
            for (Path p : ds) {
                String f = p.getFileName().toString();
                out.add(f.substring(0, f.length() - 5));
            }
        } catch (IOException e) {
            P8Client.LOG.warn("Could not list profiles", e);
        }
        Collections.sort(out);
        return out;
    }

    public void loadActive() {
        try {
            if (Files.isRegularFile(activeFile)) {
                String name = Files.readString(activeFile, StandardCharsets.UTF_8).trim();
                if (validName(name)) active = name;
            }
        } catch (IOException e) {
            P8Client.LOG.warn("Could not read active profile name; using '{}'", active, e);
        }
        if (Files.isRegularFile(profilePath(active))) load(active);
        else P8Client.LOG.info("No profile '{}' yet; starting with defaults", active);
    }

    /** @return null on success, otherwise a human readable error. */
    public String saveActive() { return save(active); }

    /** @return null on success, otherwise a human readable error. */
    public String save(String name) {
        if (!validName(name)) return "Invalid profile name (letters, digits, _ and -, max 32)";
        JsonObject rootObj = new JsonObject();
        rootObj.addProperty("version", VERSION);
        JsonObject mods = new JsonObject();
        for (Module m : modules.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.isEnabled());
            o.addProperty("key", m.getKey());
            JsonObject s = new JsonObject();
            for (Setting<?> set : m.getSettings()) s.add(set.getName(), set.toJson());
            o.add("settings", s);
            mods.add(m.getName(), o);
        }
        rootObj.add("modules", mods);
        JsonObject gui = new JsonObject();
        for (var e : panels.entrySet()) {
            JsonObject p = new JsonObject();
            p.addProperty("x", e.getValue().x);
            p.addProperty("y", e.getValue().y);
            p.addProperty("open", e.getValue().open);
            gui.add(e.getKey().name(), p);
        }
        rootObj.add("gui", gui);

        Path target = profilePath(name);
        Path tmp = target.resolveSibling(name + ".json.tmp");
        try {
            Files.createDirectories(profiles);
            Files.writeString(tmp, GSON.toJson(rootObj), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            active = name;
            Files.writeString(activeFile, name, StandardCharsets.UTF_8);
            return null;
        } catch (IOException e) {
            P8Client.LOG.error("Failed to save profile {}", name, e);
            return "Save failed: " + e.getMessage();
        }
    }

    /** @return null on success, otherwise a human readable error. Warnings go to lastWarnings(). */
    public String load(String name) {
        lastWarnings.clear();
        if (!validName(name)) return "Invalid profile name";
        Path path = profilePath(name);
        if (!Files.isRegularFile(path)) return "No profile named " + name;

        JsonObject rootObj;
        try {
            JsonElement parsed = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8));
            if (!parsed.isJsonObject()) throw new JsonParseException("root is not an object");
            rootObj = parsed.getAsJsonObject();
        } catch (IOException | RuntimeException e) {
            String moved = quarantine(path);
            P8Client.LOG.error("Profile {} is malformed; moved to {}", name, moved, e);
            return "Profile is malformed; kept a copy as " + moved + " and left current settings unchanged";
        }

        JsonObject mods = rootObj.has("modules") && rootObj.get("modules").isJsonObject()
                ? rootObj.getAsJsonObject("modules") : new JsonObject();
        for (Module m : modules.all()) {
            JsonElement el = mods.get(m.getName());
            if (el == null || !el.isJsonObject()) continue; // new module since save: keep defaults
            JsonObject o = el.getAsJsonObject();
            if (o.has("key") && o.get("key").isJsonPrimitive() && o.get("key").getAsJsonPrimitive().isNumber()) {
                m.setKey(o.get("key").getAsInt());
            }
            JsonObject s = o.has("settings") && o.get("settings").isJsonObject() ? o.getAsJsonObject("settings") : new JsonObject();
            for (Setting<?> set : m.getSettings()) {
                JsonElement v = s.get(set.getName());
                if (v != null && !set.fromJson(v)) {
                    lastWarnings.add(m.getName() + "." + set.getName() + " had an invalid value; kept " + set.displayValue());
                }
            }
            boolean enabled = o.has("enabled") && o.get("enabled").isJsonPrimitive() && o.get("enabled").getAsBoolean();
            // Settings first, then state, so onEnable sees the loaded settings.
            m.setEnabled(enabled);
        }
        for (String unknown : mods.keySet()) {
            if (modules.byName(unknown) == null) lastWarnings.add("Unknown module '" + unknown + "' in profile (ignored, left in file)");
        }

        if (rootObj.has("gui") && rootObj.get("gui").isJsonObject()) {
            JsonObject gui = rootObj.getAsJsonObject("gui");
            for (Category c : Category.values()) {
                JsonElement el = gui.get(c.name());
                if (el == null || !el.isJsonObject()) continue;
                JsonObject p = el.getAsJsonObject();
                PanelState st = panels.get(c);
                try {
                    if (p.has("x")) st.x = p.get("x").getAsInt();
                    if (p.has("y")) st.y = p.get("y").getAsInt();
                    if (p.has("open")) st.open = p.get("open").getAsBoolean();
                } catch (RuntimeException e) {
                    lastWarnings.add("GUI position for " + c.displayName + " was invalid");
                }
            }
        }
        active = name;
        try {
            Files.createDirectories(root);
            Files.writeString(activeFile, name, StandardCharsets.UTF_8);
        } catch (IOException e) {
            P8Client.LOG.warn("Could not record active profile", e);
        }
        for (String w : lastWarnings) P8Client.LOG.warn("[config] {}", w);
        return null;
    }

    private Path profilePath(String name) { return profiles.resolve(name + ".json"); }

    private static String quarantine(Path path) {
        Path dest = path.resolveSibling(path.getFileName() + ".corrupt-" + System.currentTimeMillis());
        try {
            Files.move(path, dest);
            return dest.getFileName().toString();
        } catch (IOException e) {
            P8Client.LOG.error("Could not move malformed profile aside", e);
            return path.getFileName() + " (could not move)";
        }
    }
}
