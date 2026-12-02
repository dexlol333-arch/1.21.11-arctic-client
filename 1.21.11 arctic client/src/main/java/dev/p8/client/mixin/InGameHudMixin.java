package dev.p8.client.mixin;

import dev.p8.client.P8Client;
import dev.p8.client.module.visual.Crosshair;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    /** yarn 1.21.11: private void renderCrosshair(DrawContext, RenderTickCounter) */
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void p8$crosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (!P8Client.isReady()) return;
        Crosshair c = P8Client.modules().get(Crosshair.class);
        if (c.isEnabled() && c.replacesVanilla()) {
            c.draw(context);
            ci.cancel();
        }
    }
}
