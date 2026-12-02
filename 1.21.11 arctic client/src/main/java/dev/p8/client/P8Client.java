package dev.p8.client;

import dev.p8.client.command.CommandManager;
import dev.p8.client.config.ConfigManager;
import dev.p8.client.module.ModuleManager;
import dev.p8.client.safety.RubberbandGuard;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class P8Client implements ClientModInitializer {
    public static final String ID = "p8client";
    public static final Logger LOG = LoggerFactory.getLogger("P8Client");

    private static ModuleManager modules;
    private static ConfigManager config;
    private static CommandManager commands;
    private static RubberbandGuard rubberband;
    private static volatile boolean ready;

    @Override
    public void onInitializeClient() {
        modules = new ModuleManager();
        modules.init();
        rubberband = new RubberbandGuard();
        config = new ConfigManager(modules);
        commands = new CommandManager(modules, config);

        config.loadActive();
        ready = true;

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            rubberband.tick();
            modules.onTick(mc);
        });

        HudElementRegistry.addLast(Identifier.of(ID, "hud"), (context, tickCounter) -> modules.onRender2D(context, tickCounter));

        ClientSendMessageEvents.ALLOW_CHAT.register(message -> !commands.tryHandle(message));

        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            // Disable first so modules restore any vanilla state (gamma, held keys) before options are written.
            for (var m : modules.all()) {
                if (m.isEnabled()) m.onShutdown();
            }
            config.saveActive();
        });

        LOG.info("P8 Client initialised with {} modules", modules.all().size());
    }

    public static boolean isReady() { return ready; }
    public static ModuleManager modules() { return modules; }
    public static ConfigManager config() { return config; }
    public static RubberbandGuard rubberband() { return rubberband; }
}
