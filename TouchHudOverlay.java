package com.klugon.builder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class TouchHudOverlay {
    public static boolean dockLeft = true;

    public static void render(DrawContext context, MinecraftClient client) {
        if (client.player == null || client.options.hudHidden) return;
        if (!BuilderConfig.builderEnabled && !BuilderConfig.autoDigEnabled && !BuilderConfig.freecamEnabled) return;

        int screenW = client.getWindow().getScaledWidth();
        int boxW = 152;
        int boxH = 44;
        int x = dockLeft ? 8 : Math.max(8, screenW - boxW - 8);
        int y = 8;

        boolean soft = ThemeManager.useSoftWhiteUi();
        int bg = soft ? 0xE0F4F7FA : 0xCC12151C;
        int border = soft ? ThemeManager.PANEL_BORDER : 0xFF2B3444;
        int fg = soft ? ThemeManager.TEXT_DARK : 0xFFE2E8F0;

        context.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, border);
        context.fill(x, y, x + boxW, y + boxH, bg);

        int stopW = 36;
        int stopX = x + boxW - stopW - 4;
        int stopY = y + 4;
        context.fill(stopX, stopY, stopX + stopW, stopY + 14, 0xFFD9534F);
        context.drawCenteredTextWithShadow(client.textRenderer, "STOP", stopX + stopW / 2, stopY + 3, 0xFFFFFF);

        String mode = BuilderConfig.autoDigEnabled
                ? (BuilderConfig.dig3x3Mode ? "DIG 3x3" : "DIG 1x1")
                : "BUILD " + BuilderConfig.blocksPerSecond + "/s";

        context.drawTextWithShadow(client.textRenderer, mode, x + 6, y + 6, fg);
        context.drawTextWithShadow(client.textRenderer, "AH: " + BuilderConfig.estimatedTotalCost + "/1M", x + 6, y + 19, soft ? 0xFFB45309 : 0xFFBB44);
        context.drawTextWithShadow(client.textRenderer, "Kazi: " + AutoDigController.getSelectedCount(), x + 6, y + 31, soft ? ThemeManager.TEXT_MUTED : 0x94A3B8);
    }

    public static void emergencyStop(MinecraftClient client) {
        BuilderConfig.builderEnabled = false;
        BuilderConfig.autoDigEnabled = false;
        BuilderConfig.freecamEnabled = false;
        BuilderConfig.statusText = "Acil durdurma (STOP)";
        ThemeManager.playAlertSoft(client);
    }
}
