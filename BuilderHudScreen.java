package com.klugon.builder;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class BuilderHudScreen extends Screen {
    private int profileIdx = 0;

    public BuilderHudScreen() {
        super(Text.literal("Klugon SMP Panel"));
    }

    @Override
    protected void init() {
        super.init();
        ThemeManager.playPanelOpen(this.client);

        int btnWidth = 232;
        int btnHeight = 24;
        int x = this.width / 2 - btnWidth / 2;
        int y = this.height / 2 - 118;
        int gap = 27;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("1. Auto Builder: " + (BuilderConfig.builderEnabled ? "AÇIK" : "KAPALI")),
                btn -> {
                    ThemeManager.playSoftClick(this.client);
                    BuilderConfig.builderEnabled = !BuilderConfig.builderEnabled;
                    btn.setMessage(Text.literal("1. Auto Builder: " + (BuilderConfig.builderEnabled ? "AÇIK" : "KAPALI")));
                }).dimensions(x, y, btnWidth, btnHeight).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("2. İnşa Hızı: " + BuilderConfig.blocksPerSecond + " Blok/sn"),
                btn -> {
                    ThemeManager.playSoftClick(this.client);
                    BuilderConfig.blocksPerSecond = BuilderConfig.blocksPerSecond == 1 ? 2 : 1;
                    btn.setMessage(Text.literal("2. İnşa Hızı: " + BuilderConfig.blocksPerSecond + " Blok/sn"));
                }).dimensions(x, y + gap, btnWidth, btnHeight).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("3. /ah Oto-Alım (Max 1M): " + (BuilderConfig.autoBuyAh ? "AÇIK" : "KAPALI")),
                btn -> {
                    ThemeManager.playSoftClick(this.client);
                    BuilderConfig.autoBuyAh = !BuilderConfig.autoBuyAh;
                    btn.setMessage(Text.literal("3. /ah Oto-Alım (Max 1M): " + (BuilderConfig.autoBuyAh ? "AÇIK" : "KAPALI")));
                }).dimensions(x, y + gap * 2, btnWidth, btnHeight).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("4. Freecam: " + (BuilderConfig.freecamEnabled ? "AÇIK" : "KAPALI")),
                btn -> {
                    if (this.client != null) FreecamController.toggle(this.client);
                    btn.setMessage(Text.literal("4. Freecam: " + (BuilderConfig.freecamEnabled ? "AÇIK" : "KAPALI")));
                }).dimensions(x, y + gap * 3, btnWidth, btnHeight).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("5. Auto Dig: " + (BuilderConfig.autoDigEnabled ? "AÇIK" : "KAPALI")),
                btn -> {
                    ThemeManager.playSoftClick(this.client);
                    BuilderConfig.autoDigEnabled = !BuilderConfig.autoDigEnabled;
                    btn.setMessage(Text.literal("5. Auto Dig: " + (BuilderConfig.autoDigEnabled ? "AÇIK" : "KAPALI")));
                }).dimensions(x, y + gap * 4, btnWidth, btnHeight).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("6. Kazma Tipi: " + (BuilderConfig.dig3x3Mode ? "3x3 Kazma" : "Normal Kazma")),
                btn -> {
                    ThemeManager.playSoftClick(this.client);
                    BuilderConfig.dig3x3Mode = !BuilderConfig.dig3x3Mode;
                    btn.setMessage(Text.literal("6. Kazma Tipi: " + (BuilderConfig.dig3x3Mode ? "3x3 Kazma" : "Normal Kazma")));
                }).dimensions(x, y + gap * 5, btnWidth, btnHeight).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("7. Kazı Seçimini Temizle (" + AutoDigController.getSelectedCount() + ")"),
                btn -> {
                    ThemeManager.playSoftClick(this.client);
                    AutoDigController.clearSelection();
                    btn.setMessage(Text.literal("7. Kazı Seçimini Temizle (0)"));
                }).dimensions(x, y + gap * 6, btnWidth, btnHeight).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("8. Malzeme & /ah Hesaplayıcı"),
                btn -> {
                    ThemeManager.playSoftClick(this.client);
                    if (this.client != null) this.client.setScreen(new MaterialCalculatorScreen(this));
                }).dimensions(x, y + gap * 7, btnWidth, btnHeight).build());

        String[] names = ProfileManager.profileNames();
        addDrawableChild(ButtonWidget.builder(
                Text.literal("9. Profil: " + names[profileIdx]),
                btn -> {
                    ThemeManager.playSoftClick(this.client);
                    profileIdx = (profileIdx + 1) % names.length;
                    String chosen = names[profileIdx];
                    ProfileManager.applyProfile(chosen);
                    btn.setMessage(Text.literal("9. Profil: " + chosen));
                }).dimensions(x, y + gap * 8, btnWidth, btnHeight).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int left = this.width / 2 - 142;
        int right = this.width / 2 + 142;
        int top = this.height / 2 - 148;
        int bottom = this.height / 2 + 152;

        boolean soft = ThemeManager.useSoftWhiteUi();
        if (soft) context.fill(0, 0, this.width, this.height, ThemeManager.SCREEN_WASH);

        context.fill(left - 1, top - 1, right + 1, bottom + 1, soft ? ThemeManager.PANEL_BORDER : 0xFF232A36);
        context.fill(left, top, right, bottom, soft ? ThemeManager.PANEL_BG : 0xE612151C);
        context.fill(left, top, right, top + 3, soft ? ThemeManager.ACCENT_SOFT : 0xFF33CCFF);

        super.render(context, mouseX, mouseY, delta);

        int titleColor = soft ? ThemeManager.TEXT_DARK : 0x55FFFF;
        int costColor = soft ? 0xFFB45309 : 0xFFBB44;
        int statusColor = soft ? 0xFF0F766E : 0x99FFAA;

        context.drawCenteredTextWithShadow(this.textRenderer, "KLUGON SMP BUILDER PANEL", this.width / 2, top + 10, titleColor);
        context.drawCenteredTextWithShadow(this.textRenderer,
                "Tahmini /ah: " + BuilderConfig.estimatedTotalCost + " / 1.000.000",
                this.width / 2, bottom - 30, costColor);
        context.drawCenteredTextWithShadow(this.textRenderer,
                "Durum: " + BuilderConfig.statusText,
                this.width / 2, bottom - 15, statusColor);
    }
}
