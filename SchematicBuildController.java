package com.klugon.builder;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.NoteBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class SchematicBuildController {
    private static int tickCounter = 0;
    private static final Queue<BlockPos> buildQueue = new ArrayDeque<>();
    private static boolean schematicDetected = false;

    public static Collection<BlockPos> getQueueSnapshot() {
        return Collections.unmodifiableCollection(buildQueue);
    }

    public static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        tickCounter++;
        if (!schematicDetected && tickCounter % 40 == 0) {
            scanLitematicaPlacement();
        }

        if (!BuilderConfig.builderEnabled || buildQueue.isEmpty()) return;
        if (tickCounter % 20 != 0) return;

        int quota = Math.max(1, Math.min(2, BuilderConfig.blocksPerSecond));
        Map<Item, Integer> missing = computeMissingMaterials();

        if (!AhEconomyManager.canAffordWithinLimit(missing)) {
            BuilderConfig.builderEnabled = false;
            ThemeManager.playAlertSoft(client);
            return;
        }

        for (int i = 0; i < quota && !buildQueue.isEmpty(); i++) {
            BlockPos target = buildQueue.poll();
            placeBlockWithScaffoldingIfNeeded(client, target);
        }
    }

    public static void lookForFacing(MinecraftClient client, Direction targetFacing, boolean facePlayer) {
        if (client.player == null || client.getNetworkHandler() == null) return;
        Direction lookDir = facePlayer ? targetFacing.getOpposite() : targetFacing;

        float yaw = client.player.getYaw();
        float pitch = 0f;

        switch (lookDir) {
            case SOUTH -> yaw = 0f;
            case WEST  -> yaw = 90f;
            case NORTH -> yaw = 180f;
            case EAST  -> yaw = -90f;
            case UP    -> pitch = -90f;
            case DOWN  -> pitch = 90f;
        }

        client.player.setYaw(yaw);
        client.player.setPitch(pitch);
        client.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(yaw, pitch, client.player.isOnGround()));
    }

    public static void tuneNoteBlockIfNeeded(MinecraftClient client, BlockPos pos, int targetNote) {
        if (client.world == null || client.player == null || client.interactionManager == null) return;
        BlockState state = client.world.getBlockState(pos);
        if (!state.isOf(Blocks.NOTE_BLOCK)) return;
        if (!client.world.getBlockState(pos.up()).isAir()) return;

        int clamped = Math.max(0, Math.min(24, targetNote));
        int current = state.get(NoteBlock.NOTE);
        int clicks = (clamped - current + 25) % 25;

        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(pos), Direction.UP, pos, false);
        for (int i = 0; i < clicks; i++) {
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
        }
    }

    private static void scanLitematicaPlacement() {
        try {
            Class<?> managerCls = Class.forName("fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager");
            Object instance = managerCls.getMethod("getInstance").invoke(null);
            Object selected = managerCls.getMethod("getSelectedSchematicPlacement").invoke(instance);
            if (selected != null) {
                schematicDetected = true;
                BuilderConfig.statusText = "Litematica şematiği algılandı";
            }
        } catch (Throwable ignored) {
        }
    }

    private static Map<Item, Integer> computeMissingMaterials() {
        Map<Item, Integer> missing = new LinkedHashMap<>();
        int needed = Math.min(buildQueue.size(), 64);
        if (needed > 0) missing.put(Items.STONE_BRICKS, needed);
        return missing;
    }

    private static void placeBlockWithScaffoldingIfNeeded(MinecraftClient client, BlockPos target) {
        if (client.player == null || client.interactionManager == null) return;

        double dy = target.getY() - client.player.getY();
        if (dy > 3.5 && BuilderConfig.useScaffolding) {
            BlockPos below = client.player.getBlockPos().down();
            BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(below), Direction.UP, below, false);
            client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
            BuilderConfig.statusText = "İskele ile yükseliniyor -> Y:" + target.getY();
            return;
        }

        BlockState current = client.world.getBlockState(target);
        if (!current.isAir()) return;

        BlockPos support = target.down();
        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(support), Direction.UP, support, false);
        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, hit);
        BuilderConfig.statusText = "Blok yerleştirildi: " + target.toShortString();
    }
}
