package dev.p8.client.mixin;

import dev.p8.client.P8Client;
import dev.p8.client.module.combat.Reach;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    /** Reach: raises the local player's entity interaction range used for crosshair targeting. */
    @Inject(method = "getEntityInteractionRange", at = @At("RETURN"), cancellable = true)
    private void p8$entityRange(CallbackInfoReturnable<Double> cir) {
        if (!P8Client.isReady()) return;
        if ((Object) this != MinecraftClient.getInstance().player) return;
        Reach reach = P8Client.modules().get(Reach.class);
        if (reach.isEnabled()) cir.setReturnValue(Math.max(cir.getReturnValueD(), reach.range()));
    }
}
