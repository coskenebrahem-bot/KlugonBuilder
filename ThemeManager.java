package com.klugon.builder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class ThemeManager {
    public static boolean softWhiteMenuEnabled = true;
    public static boolean softSoundsEnabled = true;

    // Soft beyaz UI renkleri (shader/blur olmadan hafif fill)
    public static final int PANEL_BG = 0xEBF4F7FA;
    public static final int PANEL_BORDER = 0xFFD5DEE7;
    public static final int ACCENT_SOFT = 0xFF5B8DEF;
    public static final int TEXT_DARK = 0xFF1E293B;
    public static final int TEXT_MUTED = 0xFF526071;
    public static final int SCREEN_WASH = 0xB8F5F7FA;

    private static long lastSoundMs = 0L;

    public static boolean useSoftWhiteUi() {
        return (BuilderConfig.builderEnabled || BuilderConfig.autoDigEnabled || BuilderConfig.freecamEnabled)
                && softWhiteMenuEnabled;
    }

    public static void playSoftClick(MinecraftClient client) {
        playSound(client, SoundEvents.UI_BUTTON_CLICK.value(), 0.35f, 1.35f);
    }

    public static void playPanelOpen(MinecraftClient client) {
        playSound(client, SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 0.45f, 1.2f);
    }

    public static void playAlertSoft(MinecraftClient client) {
        playSound(client, SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 0.40f, 0.9f);
    }

    private static void playSound(MinecraftClient client, SoundEvent event, float volume, float pitch) {
        if (!softSoundsEnabled || client == null || client.getSoundManager() == null) return;
        long now = System.currentTimeMillis();
        if (now - lastSoundMs < 80L) return;
        lastSoundMs = now;
        client.getSoundManager().play(PositionedSoundInstance.master(event, pitch, volume));
    }
}
