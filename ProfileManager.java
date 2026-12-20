package com.klugon.builder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class ProfileManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, ProfileData>>() {}.getType();
    private static final Path FILE_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("klugon_builder_profiles.json");

    public static class ProfileData {
        public boolean autoBuyAh = true;
        public boolean useScaffolding = true;
        public boolean dig3x3Mode = false;
        public int blocksPerSecond = 1;
        public boolean softWhiteMenu = true;
        public boolean softSounds = true;
        public boolean compactHudLeft = true;
    }

    private static final Map<String, ProfileData> profiles = new LinkedHashMap<>();

    static {
        initDefaults();
        loadFromDisk();
    }

    private static void initDefaults() {
        ProfileData klugon = new ProfileData();
        ProfileData digFarm = new ProfileData();
        digFarm.autoBuyAh = false;
        digFarm.blocksPerSecond = 2;
        digFarm.dig3x3Mode = true;

        ProfileData softTablet = new ProfileData();
        softTablet.softSounds = false;
        softTablet.compactHudLeft = false;

        profiles.put("Klugon SMP", klugon);
        profiles.put("Farm/Kazı", digFarm);
        profiles.put("Soft Tablet", softTablet);
    }

    public static void saveProfile(String name) {
        ProfileData data = new ProfileData();
        data.autoBuyAh = BuilderConfig.autoBuyAh;
        data.useScaffolding = BuilderConfig.useScaffolding;
        data.dig3x3Mode = BuilderConfig.dig3x3Mode;
        data.blocksPerSecond = BuilderConfig.blocksPerSecond;
        data.softWhiteMenu = ThemeManager.softWhiteMenuEnabled;
        data.softSounds = ThemeManager.softSoundsEnabled;
        data.compactHudLeft = TouchHudOverlay.dockLeft;
        profiles.put(name, data);
        writeToDisk();
        BuilderConfig.statusText = "Profil kaydedildi: " + name;
    }

    public static boolean applyProfile(String name) {
        ProfileData data = profiles.get(name);
        if (data == null) return false;
        BuilderConfig.autoBuyAh = data.autoBuyAh;
        BuilderConfig.useScaffolding = data.useScaffolding;
        BuilderConfig.dig3x3Mode = data.dig3x3Mode;
        BuilderConfig.blocksPerSecond = Math.max(1, Math.min(2, data.blocksPerSecond));
        ThemeManager.softWhiteMenuEnabled = data.softWhiteMenu;
        ThemeManager.softSoundsEnabled = data.softSounds;
        TouchHudOverlay.dockLeft = data.compactHudLeft;
        BuilderConfig.statusText = "Profil yüklendi: " + name;
        return true;
    }

    public static String[] profileNames() {
        return profiles.keySet().toArray(new String[0]);
    }

    public static void loadFromDisk() {
        if (!Files.exists(FILE_PATH)) {
            writeToDisk();
            return;
        }
        try {
            String json = Files.readString(FILE_PATH, StandardCharsets.UTF_8);
            Map<String, ProfileData> loaded = GSON.fromJson(json, MAP_TYPE);
            if (loaded != null && !loaded.isEmpty()) profiles.putAll(loaded);
        } catch (IOException ignored) {
        }
    }

    private static void writeToDisk() {
        try {
            Files.createDirectories(FILE_PATH.getParent());
            Files.writeString(FILE_PATH, GSON.toJson(profiles), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
        }
    }
}
