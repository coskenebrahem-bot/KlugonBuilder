package com.klugon.builder;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.Collections;
import java.util.List;

public class MaterialCalculatorScreen extends Screen {
    private final Screen parent;
    private List<MaterialTracker.MaterialRow> rows = Collections.emptyList();
    private long totalMissingCost = 0L;

    public MaterialCalculatorScreen(Screen parent) {
        super(Text.literal("Malzeme Hesaplayıcı"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        ThemeManager.playPanelOpen(this.client);
        recalculate();

        int panelW = Math.min(340, this.width - 24);
        int x = this.width / 2 - panelW / 2;
        int bottomY = this.height / 2 + 92;

        addDrawableChild(ButtonWidget.builder(Text.literal("Yenile"), btn -> {
            ThemeManager.playSoftClick(this.client);
            recalculate();
        }).dimensions(x, bottomY, 96, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Eksik /ah Ara"), btn -> {
            ThemeManager.playSoftClick(this.client);
            buyFirstMissing();
        }).dimensions(x + 104, bottomY, 132, 24).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Geri"), btn -> {
            ThemeManager.playSoftClick(this.client);
            if (this.client != null) this.client.setScreen(parent);
        }).dimensions(x + 244, bottomY, 96, 24).build());
    }

    private void recalculate() {
        rows = MaterialTracker.calculateFromQueue(this.client, SchematicBuildController.getQueueSnapshot());
        totalMissingCost = 0L;
        for (MaterialTracker.MaterialRow row : rows) totalMissingCost += row.missingCost;
        if (totalMissingCost > BuilderConfig.MAX_BUDGET) ThemeManager.playAlertSoft(this.client);
    }

    private void buyFirstMissing() {
        if (this.client == null || !BuilderConfig.autoBuyAh) {
            BuilderConfig.statusText = "/ah Oto-Alım kapalı";
            return;
        }
        for (MaterialTracker.MaterialRow row : rows) {
            if (row.missing > 0 && !row.overBudget) {
                AhEconomyManager.requestAhBuy(this.client, row.label);
                return;
            }
        }
        BuilderConfig.statusText = "1M içinde alınacak eksik malzeme yok";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int panelW = Math.min(340, this.width - 24);
        int left = this.width / 2 - panelW / 2;
        int right = left + panelW;
        int top = this.height / 2 - 122;
        int bottom = this.height / 2 + 124;

        boolean soft = ThemeManager.useSoftWhiteUi();
        if (soft) context.fill(0, 0, this.width, this.height, ThemeManager.SCREEN_WASH);

        context.fill(left - 1, top - 1, right + 1, bottom + 1, soft ? ThemeManager.PANEL_BORDER : 0xFF2B3444);
        context.fill(left, top, right, bottom, soft ? ThemeManager.PANEL_BG : 0xE612151C);
        context.fill(left, top, right, top + 3, soft ? ThemeManager.ACCENT_SOFT : 0xFF33CCFF);

        super.render(context, mouseX, mouseY, delta);

        int titleColor = soft ? ThemeManager.TEXT_DARK : 0x55FFFF;
        int mutedColor = soft ? ThemeManager.TEXT_MUTED : 0x94A3B8;

        context.drawCenteredTextWithShadow(this.textRenderer, "MALZEME & /AH HESAPLAYICI", this.width / 2, top + 10, titleColor);
        context.drawTextWithShadow(this.textRenderer, "Malzeme", left + 10, top + 30, mutedColor);
        context.drawTextWithShadow(this.textRenderer, "Elde/Lazım", left + 135, top + 30, mutedColor);
        context.drawTextWithShadow(this.textRenderer, "Eksik Tutar", right - 95, top + 30, mutedColor);

        int y = top + 46;
        int maxRows = Math.min(rows.size(), 5);
        for (int i = 0; i < maxRows; i++) {
            MaterialTracker.MaterialRow row = rows.get(i);
            int rowColor = row.overBudget ? 0xFFDC2626 : (soft ? ThemeManager.TEXT_DARK : 0xE2E8F0);
            context.drawItem(row.item.getDefaultStack(), left + 8, y - 3);
            context.drawTextWithShadow(this.textRenderer, row.label, left + 28, y + 2, rowColor);
            context.drawTextWithShadow(this.textRenderer, row.owned + "/" + row.needed + " (-" + row.missing + ")", left + 135, y + 2, mutedColor);
            context.drawTextWithShadow(this.textRenderer, String.valueOf(row.missingCost), right - 95, y + 2, rowColor);
            y += 24;
        }

        boolean overLimit = totalMissingCost > BuilderConfig.MAX_BUDGET;
        int totalColor = overLimit ? 0xFFDC2626 : (soft ? 0xFF0F766E : 0x99FFAA);
        context.drawTextWithShadow(
                this.textRenderer,
                "Toplam Eksik: " + totalMissingCost + " / 1.000.000" + (overLimit ? " [LİMİT AŞILDI]" : ""),
                left + 10, bottom - 52, totalColor
        );
    }
}
