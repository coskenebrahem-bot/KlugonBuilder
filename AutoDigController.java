package com.klugon.builder;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.*;

public class AutoDigController {
    private static final Set<BlockPos> selectedPositions = new LinkedHashSet<>();
    private static final Queue<BlockPos> digQueue = new ArrayDeque<>();
    private static BlockPos lastRecordedPos = null;
    private static int tickCounter = 0;

    private static final Set<Block> PROTECTED_BLOCKS = Set.of(
            Blocks.BEDROCK,
            Blocks.BARRIER,
            Blocks.COMMAND_BLOCK,
            Blocks.CHEST,
            Blocks.TRAPPED_CHEST,
            Blocks.ENDER_CHEST,
            Blocks.BARREL,
            Blocks.FURNACE,
            Blocks.BLAST_FURNACE,
            Blocks.SMOKER,
            Blocks.HOPPER,
            Blocks.SHULKER_BOX,
            Blocks.WHITE_SHULKER_BOX,
            Blocks.BLACK_SHULKER_BOX,
            Blocks.BLUE_SHULKER_BOX,
            Blocks.RED_SHULKER_BOX,
            Blocks.GREEN_SHULKER_BOX,
            Blocks.YELLOW_SHULKER_BOX
    );

    public static void clearSelection() {
        selectedPositions.clear();
        digQueue.clear();
        lastRecordedPos = null;
        BuilderConfig.statusText = "Kazı seçimi temizlendi";
    }

    public static int getSelectedCount() {
        return selectedPositions.size();
    }

    public static void onClientTick(MinecraftClient client) {
        if (!BuilderConfig.autoDigEnabled || client.player == null || client.world == null || client.interactionManager == null) {
            return;
        }

        tickCounter++;

        BlockPos feet = client.player.getBlockPos();
        if (client.world.getBlockState(feet.down()).isAir()) {
            BuilderConfig.statusText = "Uyarı: Altın boş - Auto Dig duraklatıldı";
            if (tickCounter % 40 == 0) ThemeManager.playAlertSoft(client);
            return;
        }

        if (tickCounter % BuilderConfig.SCAN_INTERVAL_TICKS == 0 && !feet.equals(lastRecordedPos)) {
            lastRecordedPos = feet;
            recordPathAt(client, feet);
        }

        if (tickCounter % 2 != 0 || digQueue.isEmpty()) return;

        BlockPos target = digQueue.poll();
        if (target == null) return;

        BlockState state = client.world.getBlockState(target);
        if (state.isAir() || state.getHardness(client.world, target) < 0) return;

        if (isProtectedBlock(state) || isNearLiquid(client, target)) {
            BuilderConfig.statusText = "Atlandı (korumalı/sıvı): " + target.toShortString();
            return;
        }

        double distSq = client.player.squaredDistanceTo(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5);
        if (distSq <= 25.0) {
            client.interactionManager.updateBlockBreakingProgress(target, Direction.UP);
            BuilderConfig.statusText = (BuilderConfig.dig3x3Mode ? "3x3 Kazı: " : "Normal Kazı: ") + target.toShortString();
        }
    }

    private static void recordPathAt(MinecraftClient client, BlockPos feet) {
        int radius = BuilderConfig.dig3x3Mode ? 1 : 0;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    BlockPos pos = feet.add(dx, dy, dz);
                    BlockState state = client.world.getBlockState(pos);
                    if (state.isAir() || isProtectedBlock(state) || isNearLiquid(client, pos)) continue;

                    if (selectedPositions.size() >= BuilderConfig.MAX_SELECTED_DIG_BLOCKS) {
                        Iterator<BlockPos> it = selectedPositions.iterator();
                        if (it.hasNext()) {
                            it.next();
                            it.remove();
                        }
                    }
                    if (selectedPositions.add(pos)) {
                        digQueue.add(pos);
                    }
                }
            }
        }
    }

    private static boolean isProtectedBlock(BlockState state) {
        return PROTECTED_BLOCKS.contains(state.getBlock());
    }

    private static boolean isNearLiquid(MinecraftClient client, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            FluidState fluid = client.world.getFluidState(pos.offset(dir));
            if (!fluid.isEmpty()) return true;
        }
        return false;
    }
}
