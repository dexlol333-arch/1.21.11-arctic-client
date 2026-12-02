package dev.p8.client.module.movement;

import dev.p8.client.P8Client;
import dev.p8.client.module.Category;
import dev.p8.client.module.Module;
import dev.p8.client.setting.BoolSetting;
import dev.p8.client.setting.NumberSetting;
import dev.p8.client.util.Rotations;
import dev.p8.client.util.WorldUtil;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Places a block under the player whenever the block below is replaceable.
 * With Rotate on, the view turns to the placement face one tick before placing, so the server
 * receives the matching rotation in the movement packet before the placement packet.
 * Pauses while the rubberband guard is backing off.
 */
public final class Scaffold extends Module {
    private final BoolSetting rotate = add(new BoolSetting("Rotate", true));
    private final BoolSetting autoSwitch = add(new BoolSetting("Auto Switch", true));
    private final NumberSetting delay = add(new NumberSetting("Delay", 1, 0, 10, 1));
    private final BoolSetting swing = add(new BoolSetting("Swing", true));

    private BlockHitResult pending;
    private int cooldown;
    private int previousSlot = -1;

    public Scaffold() {
        super("Scaffold", Category.MOVEMENT);
    }

    @Override
    protected void onEnable() {
        pending = null;
        cooldown = 0;
        previousSlot = inGame() ? mc.player.getInventory().getSelectedSlot() : -1;
    }

    @Override
    protected void onDisable() {
        pending = null;
        if (inGame() && autoSwitch.on() && previousSlot >= 0) {
            mc.player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
    }

    @Override
    public void onTick() {
        if (!inGame() || mc.currentScreen != null) return;
        if (P8Client.rubberband().isBackingOff()) { pending = null; return; }
        if (cooldown > 0) { cooldown--; return; }

        if (pending != null) {
            BlockHitResult hit = pending;
            pending = null;
            if (mc.world.getBlockState(hit.getBlockPos().offset(hit.getSide())).isReplaceable()) place(hit);
            return;
        }

        BlockPos below = BlockPos.ofFloored(mc.player.getX(), mc.player.getY() - 0.5, mc.player.getZ());
        if (!mc.world.getBlockState(below).isReplaceable()) return;
        BlockHitResult hit = findFace(below);
        if (hit == null) return;

        int slot = WorldUtil.blockSlot();
        if (slot < 0) return;
        if (slot != mc.player.getInventory().getSelectedSlot()) {
            if (!autoSwitch.on()) return;
            mc.player.getInventory().setSelectedSlot(slot);
        }

        if (rotate.on()) {
            float[] rot = Rotations.toward(mc.player.getEyePos(), hit.getPos());
            mc.player.setYaw(rot[0]);
            mc.player.setPitch(MathHelper.clamp(rot[1], -90f, 90f));
            pending = hit; // place next tick, after the rotation has been sent
        } else {
            place(hit);
        }
    }

    private void place(BlockHitResult hit) {
        ActionResult r = mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        if (r.isAccepted() && swing.on()) mc.player.swingHand(Hand.MAIN_HAND);
        cooldown = delay.getI();
    }

    /** A solid neighbour of {@code target} and the face of it that touches {@code target}. */
    private BlockHitResult findFace(BlockPos target) {
        Direction[] order = {Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        Vec3d eye = mc.player.getEyePos();
        double reach = mc.player.getBlockInteractionRange();
        for (Direction d : order) {
            BlockPos neighbour = target.offset(d);
            if (!WorldUtil.solid(mc.world, neighbour)) continue;
            Direction face = d.getOpposite();
            Vec3d hitPos = Vec3d.ofCenter(neighbour).add(face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
            if (eye.squaredDistanceTo(hitPos) > reach * reach) continue;
            return new BlockHitResult(hitPos, face, neighbour, false);
        }
        return null;
    }
}
