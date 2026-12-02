package dev.p8.client.mixin;

import dev.p8.client.P8Client;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public abstract class ClientPlayerInteractionManagerMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void p8$attack(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (!P8Client.isReady() || player != MinecraftClient.getInstance().player) return;
        P8Client.modules().onAttack(target);
    }
}
