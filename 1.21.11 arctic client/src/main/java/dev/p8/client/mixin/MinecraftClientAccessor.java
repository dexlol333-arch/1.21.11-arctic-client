package dev.p8.client.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MinecraftClient.class)
public interface MinecraftClientAccessor {
    /** yarn 1.21.11: private boolean doAttack() */
    @Invoker("doAttack")
    boolean p8$doAttack();

    /** yarn 1.21.11: private void doItemUse() */
    @Invoker("doItemUse")
    void p8$doItemUse();

    /** yarn 1.21.11: private int itemUseCooldown */
    @Accessor("itemUseCooldown")
    int p8$getItemUseCooldown();

    @Accessor("itemUseCooldown")
    void p8$setItemUseCooldown(int value);

    /** yarn 1.21.11: protected int attackCooldown */
    @Accessor("attackCooldown")
    int p8$getAttackCooldown();
}
