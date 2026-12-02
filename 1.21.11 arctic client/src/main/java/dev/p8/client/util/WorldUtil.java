package dev.p8.client.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class WorldUtil {
    private WorldUtil() { }

    public static boolean solid(World world, BlockPos pos) {
        return !world.getBlockState(pos).getCollisionShape(world, pos).isEmpty();
    }

    /**
     * Whether the player's footprint, moved horizontally to {@code at}, would still stand on a block.
     * Mirrors vanilla sneak-edge logic closely enough for edge prediction: any corner over a
     * collidable block counts as supported.
     */
    public static boolean footprintSupported(World world, Box box, Vec3d current, Vec3d at) {
        double dx = at.x - current.x;
        double dz = at.z - current.z;
        double inset = 0.001;
        double y = box.minY - 0.01;
        double[][] corners = {
                {box.minX + dx + inset, box.minZ + dz + inset},
                {box.minX + dx + inset, box.maxZ + dz - inset},
                {box.maxX + dx - inset, box.minZ + dz + inset},
                {box.maxX + dx - inset, box.maxZ + dz - inset},
        };
        for (double[] c : corners) {
            if (solid(world, BlockPos.ofFloored(c[0], y, c[1]))) return true;
        }
        return false;
    }

    /** Hotbar slot holding a block item, preferring the selected slot; -1 if none. */
    public static int blockSlot() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return -1;
        PlayerInventory inv = mc.player.getInventory();
        int selected = inv.getSelectedSlot();
        if (isPlaceableBlock(inv.getStack(selected))) return selected;
        int best = -1;
        int bestCount = 0;
        for (int i = 0; i < PlayerInventory.getHotbarSize(); i++) {
            ItemStack s = inv.getStack(i);
            if (isPlaceableBlock(s) && s.getCount() > bestCount) {
                best = i;
                bestCount = s.getCount();
            }
        }
        return best;
    }

    public static boolean isPlaceableBlock(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof BlockItem;
    }
}
