package dev.p8.client.mixin;

import dev.p8.client.P8Client;
import dev.p8.client.module.visual.Esp;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    /** ESP: force the vanilla glow-outline pass for selected entities. */
    @Inject(method = "hasOutline", at = @At("RETURN"), cancellable = true)
    private void p8$hasOutline(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() || !P8Client.isReady()) return;
        Esp esp = P8Client.modules().get(Esp.class);
        if (esp.isEnabled() && esp.shouldOutline(entity)) cir.setReturnValue(true);
    }
}
