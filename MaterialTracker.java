package com.klugon.builder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

import java.util.*;

public class MaterialTracker {
    public static class MaterialRow {
        public final Item item;
        public final String label;
        public final int needed;
        public final int owned;
        public final int missing;
        public final long unitPrice;
        public final long missingCost;
        public final boolean overBudget;

        public MaterialRow(Item item, String label, int needed, int owned, int missing,
                           long unitPrice, long missingCost, boolean overBudget) {
            this.item = item;
            this.label = label;
            this.needed = needed;
            this.owned = owned;
            this.missing = missing;
            this.unitPrice = unitPrice;
            this.missingCost = missingCost;
            this.overBudget = overBudget;
        }
    }

    private static final Map<Item, Long> ESTIMATED_UNIT_PRICES = new LinkedHashMap<>();

    static {
        ESTIMATED_UNIT_PRICES.put(Items.SCAFFOLDING, 250L);
        ESTIMATED_UNIT_PRICES.put(Items.STONE_BRICKS, 120L);
        ESTIMATED_UNIT_PRICES.put(Items.OAK_PLANKS, 80L);
        ESTIMATED_UNIT_PRICES.put(Items.OBSERVER, 1_500L);
        ESTIMATED_UNIT_PRICES.put(Items.STICKY_PISTON, 1_200L);
        ESTIMATED_UNIT_PRICES.put(Items.REPEATER, 450L);
        ESTIMATED_UNIT_PRICES.put(Items.NOTE_BLOCK, 600L);
    }

    public static List<MaterialRow> calculateFromQueue(MinecraftClient client, Collection<BlockPos> queue) {
        Map<Item, Integer> neededMap = new LinkedHashMap<>();
        if (queue != null && !queue.isEmpty()) {
            neededMap.put(Items.STONE_BRICKS, queue.size());
        } else {
            neededMap.put(Items.SCAFFOLDING, 64);
            neededMap.put(Items.OBSERVER, 12);
            neededMap.put(Items.NOTE_BLOCK, 8);
        }

        long runningCost = 0L;
        List<MaterialRow> rows = new ArrayList<>();
        for (Map.Entry<Item, Integer> entry : neededMap.entrySet()) {
            Item item = entry.getKey();
            int needed = entry.getValue();
            int owned = countInInventory(client, item);
            int missing = Math.max(0, needed - owned);
            long unitPrice = ESTIMATED_UNIT_PRICES.getOrDefault(item, 500L);
            long cost = missing * unitPrice;
            boolean overBudget = (runningCost + cost) > BuilderConfig.MAX_BUDGET;
            runningCost += cost;
            rows.add(new MaterialRow(item, item.getName().getString(), needed, owned, missing, unitPrice, cost, overBudget));
        }

        BuilderConfig.estimatedTotalCost = runningCost;
        return rows;
    }

    public static int countInInventory(MinecraftClient client, Item target) {
        if (client == null || client.player == null) return 0;
        int total = 0;
        var inv = client.player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (!stack.isEmpty() && stack.isOf(target)) total += stack.getCount();
        }
        return total;
    }
}
