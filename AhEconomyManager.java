package com.klugon.builder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;

import java.util.LinkedHashMap;
import java.util.Map;

public class AhEconomyManager {
    private static final Map<String, Long> UNIT_PRICES = new LinkedHashMap<>();
    private static long lastCommandMs = 0L;

    static {
        UNIT_PRICES.put("scaffolding", 250L);
        UNIT_PRICES.put("stone_bricks", 120L);
        UNIT_PRICES.put("oak_planks", 80L);
    }

    public static long calculateMissingCost(Map<Item, Integer> missingCounts) {
        long total = 0L;
        for (Map.Entry<Item, Integer> entry : missingCounts.entrySet()) {
            String key = entry.getKey().toString();
            long unit = UNIT_PRICES.getOrDefault(key, 500L);
            total += unit * Math.max(0, entry.getValue());
        }
        BuilderConfig.estimatedTotalCost = total;
        return total;
    }

    public static boolean canAffordWithinLimit(Map<Item, Integer> missingCounts) {
        long total = calculateMissingCost(missingCounts);
        if (total > BuilderConfig.MAX_BUDGET) {
            BuilderConfig.statusText = "1M limit aşıldı - Alım iptal";
            return false;
        }
        return true;
    }

    public static void requestAhBuy(MinecraftClient client, String itemQuery) {
        if (client.player == null || !BuilderConfig.autoBuyAh) return;
        long now = System.currentTimeMillis();
        if (now - lastCommandMs < 2200L) return;
        lastCommandMs = now;
        BuilderConfig.statusText = "/ah aranıyor: " + itemQuery;
        client.player.networkHandler.sendChatCommand("ah search " + itemQuery);
    }

    public static void clickListingSlot(MinecraftClient client, int slotId) {
        if (client.player == null || client.interactionManager == null) return;
        ScreenHandler handler = client.player.currentScreenHandler;
        if (handler == null || slotId >= handler.slots.size()) return;
        client.interactionManager.clickSlot(handler.syncId, slotId, 0, SlotActionType.PICKUP, client.player);
    }
}
