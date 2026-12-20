package com.klugon.builder;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public class FreecamController {
    public static Vec3d camPos = Vec3d.ZERO;
    public static float camYaw = 0f;
    public static float camPitch = 0f;
    private static boolean initialized = false;

    public static void toggle(MinecraftClient client) {
        BuilderConfig.freecamEnabled = !BuilderConfig.freecamEnabled;
        if (BuilderConfig.freecamEnabled && client.player != null) {
            camPos = client.player.getEyePos();
            camYaw = client.player.getYaw();
            camPitch = client.player.getPitch();
            initialized = true;
            BuilderConfig.statusText = "Freecam AÇIK";
            ThemeManager.playSoftClick(client);
        } else {
            initialized = false;
            BuilderConfig.statusText = "Freecam KAPALI";
            ThemeManager.playSoftClick(client);
        }
    }

    public static void onTick(MinecraftClient client) {
        if (!BuilderConfig.freecamEnabled || !initialized || client.player == null) return;
        double speed = 0.45;
        Vec3d forward = Vec3d.fromPolar(camPitch, camYaw);
        Vec3d right = Vec3d.fromPolar(0f, camYaw + 90f);

        if (client.options.forwardKey.isPressed()) camPos = camPos.add(forward.multiply(speed));
        if (client.options.backKey.isPressed()) camPos = camPos.subtract(forward.multiply(speed));
        if (client.options.rightKey.isPressed()) camPos = camPos.add(right.multiply(speed));
        if (client.options.leftKey.isPressed()) camPos = camPos.subtract(right.multiply(speed));
        if (client.options.jumpKey.isPressed()) camPos = camPos.add(0, speed, 0);
        if (client.options.sneakKey.isPressed()) camPos = camPos.add(0, -speed, 0);
    }
}
