package com.klugon.builder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AhListingRecognizer {
    private static final Pattern PRICE_PATTERN =
            Pattern.compile("(?i)(\d+(?:[.,]\d+)?)\s*([kmb])?|(\d[\d.,]*)\s*(?:\$|coins?|tl)?");

    private static int pendingConfirmSlot = -1;
    private static int confirmWaitTicks = 0;

    public static class ListingMatch {
        public final int slotIndex;
        public final long unitOrTotalPrice;
        public final String rawLabel;

        public ListingMatch(int slotIndex, long unitOrTotalPrice, String rawLabel) {
            this.slotIndex = slotIndex;
            this.unitOrTotalPrice = unitOrTotalPrice;
            this.rawLabel = rawLabel;
        }
    }

    public static ListingMatch findAffordableListing(MinecraftClient client, String targetKeyword, long maxPrice) {
        if (client.player == null) return null;
        ScreenHandler handler = client.player.currentScreenHandler;
        if (handler == null) return null;

        String needle = targetKeyword == null ? "" : targetKeyword.toLowerCase(Locale.ROOT);
        int limit = Math.min(handler.slots.size(), 45);
        for (int i = 0; i < limit; i++) {
            ItemStack stack = handler.slots.get(i).getStack();
            if (stack.isEmpty()) continue;

            String name = stack.getName().getString().toLowerCase(Locale.ROOT);
            String loreText = extractLore(stack).toLowerCase(Locale.ROOT);
            String combined = name + " " + loreText;

            if (!needle.isEmpty() && !combined.contains(needle)) continue;

            long parsedPrice = parsePrice(loreText);
            if (parsedPrice > 0 && parsedPrice <= maxPrice && parsedPrice <= BuilderConfig.MAX_BUDGET) {
                return new ListingMatch(i, parsedPrice, stack.getName().getString());
            }
        }
        return null;
    }

    public static boolean beginBuyListing(MinecraftClient client, ListingMatch match, int confirmSlot) {
        if (client.player == null || client.interactionManager == null || match == null) return false;
        ScreenHandler handler = client.player.currentScreenHandler;
        if (handler == null) return false;

        BuilderConfig.estimatedTotalCost = match.unitOrTotalPrice;
        BuilderConfig.statusText = "/ah alınıyor: " + match.rawLabel + " (" + match.unitOrTotalPrice + ")";

        client.interactionManager.clickSlot(handler.syncId, match.slotIndex, 0, SlotActionType.PICKUP, client.player);
        pendingConfirmSlot = confirmSlot;
        confirmWaitTicks = 4;
        return true;
    }

    public static void onClientTick(MinecraftClient client) {
        if (pendingConfirmSlot < 0 || client.player == null || client.interactionManager == null) return;
        if (--confirmWaitTicks > 0) return;

        ScreenHandler handler = client.player.currentScreenHandler;
        if (handler != null && pendingConfirmSlot < handler.slots.size()) {
            client.interactionManager.clickSlot(handler.syncId, pendingConfirmSlot, 0, SlotActionType.PICKUP, client.player);
        }
        pendingConfirmSlot = -1;
    }

    private static String extractLore(ItemStack stack) {
        LoreComponent lore = stack.get(DataComponentTypes.LORE);
        if (lore == null) return "";
        StringBuilder sb = new StringBuilder();
        for (Text line : lore.lines()) {
            sb.append(line.getString()).append(' ');
        }
        return sb.toString();
    }

    public static long parsePrice(String text) {
        if (text == null || text.isBlank()) return -1L;
        Matcher m = PRICE_PATTERN.matcher(text);
        while (m.find()) {
            String numStr = m.group(1) != null ? m.group(1) : m.group(3);
            String suffix = m.group(2);
            if (numStr == null) continue;

            String normalized = numStr.replace(",", "");
            try {
                double val = Double.parseDouble(normalized);
                if (suffix != null) {
                    switch (suffix.toLowerCase(Locale.ROOT)) {
                        case "k" -> val *= 1_000.0;
                        case "m" -> val *= 1_000_000.0;
                        case "b" -> val *= 1_000_000_000.0;
                    }
                }
                return Math.round(val);
            } catch (NumberFormatException ignored) {
            }
        }
        return -1L;
    }
}
