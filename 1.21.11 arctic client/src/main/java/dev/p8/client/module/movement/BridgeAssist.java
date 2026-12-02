package dev.p8.client.module.movement;

import dev.p8.client.P8Client;
import dev.p8.client.mixin.MinecraftClientAccessor;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.Rng;
import dev.p8.client.util.WorldUtil;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * Speed-bridge helper for backwards bridging. It never touches your rotation: you aim at the side
 * of the edge block as you normally would, and the module
 *  1. predicts when your footprint will leave the edge and taps sneak just in time,
 *  2. right-clicks through vanilla doItemUse when your crosshair is on the face that fills the gap,
 *  3. releases sneak once you're supported again.
 * Sneak delay and hold length vary within the ranges you set so the rhythm isn't machine-identical.
 *
 * State lives in ticks because KeyboardInput only reads the sneak key once per tick.
 */
public final class BridgeAssist extends Module {
    private final NumberSetting predict = add(new NumberSetting("Predict Ticks", 2, 1, 4, 1));
    private final NumberSetting sneakDelayMax = add(new NumberSetting("Sneak Delay Max", 1, 0, 3, 1));
    private final NumberSetting holdMin = add(new NumberSetting("Hold Min", 2, 1, 8, 1));
    private final NumberSetting holdMax = add(new NumberSetting("Hold Max", 4, 1, 8, 1));
    private final BoolSetting autoPlace = add(new BoolSetting("Auto Place", true));
    private final NumberSetting placeChance = add(new NumberSetting("Place Chance", 100, 50, 100, 1).visibleWhen(autoPlace::on));
    private final BoolSetting onlyBackwards = add(new BoolSetting("Only Backwards", true));
    private final NumberSetting minPitch = add(new NumberSetting("Min Pitch", 65, 0, 90, 1));
    private final BoolSetting requireBlocks = add(new BoolSetting("Require Blocks", true));

    private enum State { IDLE, WAITING, SNEAKING }

    private State state = State.IDLE;
    private int waitTicks;
    private int holdTicks;
    private boolean forcing;

    public BridgeAssist() {
        super("BridgeAssist", Category.MOVEMENT);
    }

    @Override
    protected void onEnable() {
        state = State.IDLE;
    }

    @Override
    protected void onDisable() {
        release();
        state = State.IDLE;
    }

    @Override
    public void onTick() {
        if (!inGame() || mc.currentScreen != null || !active()) {
            release();
            state = State.IDLE;
            return;
        }

        boolean onGround = mc.player.isOnGround();
        Vec3d pos = mc.player.getEntityPos();
        Vec3d vel = mc.player.getVelocity();
        Vec3d ahead = pos.add(vel.x * predict.getI(), 0, vel.z * predict.getI());
        boolean supportedNow = WorldUtil.footprintSupported(mc.world, mc.player.getBoundingBox(), pos, pos);
        boolean supportedAhead = WorldUtil.footprintSupported(mc.world, mc.player.getBoundingBox(), pos, ahead);

        switch (state) {
            case IDLE -> {
                if (onGround && !supportedAhead) {
                    waitTicks = Rng.between(0, sneakDelayMax.getI());
                    state = State.WAITING;
                    if (waitTicks == 0 || !supportedNow) startSneak();
                }
            }
            case WAITING -> {
                // Never wait past the edge itself.
                if (--waitTicks <= 0 || !supportedNow) startSneak();
            }
            case SNEAKING -> {
                press();
                if (autoPlace.on()) tryPlace();
                if (holdTicks > 0) holdTicks--;
                boolean safe = WorldUtil.footprintSupported(mc.world, mc.player.getBoundingBox(), pos, ahead);
                if (holdTicks <= 0 && safe) {
                    release();
                    state = State.IDLE;
                }
            }
        }
    }

    private boolean active() {
        if (mc.player.getPitch() < minPitch.getF()) return false;
        if (onlyBackwards.on() && (!mc.options.backKey.isPressed() || mc.options.forwardKey.isPressed())) return false;
        if (requireBlocks.on() && !WorldUtil.isPlaceableBlock(mc.player.getMainHandStack())) return false;
        return true;
    }

    private void startSneak() {
        holdTicks = Rng.between(holdMin.getI(), holdMax.getI());
        state = State.SNEAKING;
        press();
    }

    private void tryPlace() {
        if (P8Client.rubberband().isBackingOff()) return;
        MinecraftClientAccessor acc = (MinecraftClientAccessor) mc;
        if (acc.p8$getItemUseCooldown() > 0) return;
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        Direction side = hit.getSide();
        if (side == Direction.UP) return; // that would stack on the edge, not extend the bridge
        BlockPos fill = hit.getBlockPos().offset(side);
        int floorY = BlockPos.ofFloored(mc.player.getX(), mc.player.getY() - 0.01, mc.player.getZ()).getY();
        if (fill.getY() != floorY) return;
        if (!mc.world.getBlockState(fill).isReplaceable()) return;
        if (!Rng.chance(placeChance.getD())) return;
        acc.p8$doItemUse();
    }

    private void press() {
        mc.options.sneakKey.setPressed(true);
        forcing = true;
    }

    private void release() {
        if (!forcing) return;
        forcing = false;
        if (mc.options != null) KeyBinding.updatePressedStates();
    }

    @Override
    public String getSuffix() { return autoPlace.on() ? "Auto" : "Sneak"; }
}
