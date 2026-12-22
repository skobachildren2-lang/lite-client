package com.liteclient.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.liteclient.ClientConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String DEFAULT_NAME = "default";

    public static Path getConfigDir() {
        Path dir = FabricLoader.getInstance().getConfigDir().resolve("liteclient");
        try {
            Files.createDirectories(dir);
        } catch (IOException ignored) {
        }
        return dir;
    }

    private static String sanitizeName(String raw) {
        if (raw == null || raw.isBlank()) return DEFAULT_NAME;
        String clean = raw.trim().replaceAll("[^a-zA-Z0-9_-]", "");
        return clean.isEmpty() ? DEFAULT_NAME : clean;
    }

    public static Path getConfigFile(String name) {
        return getConfigDir().resolve(sanitizeName(name) + ".json");
    }

    public static boolean saveConfig(String name) {
        Path file = getConfigFile(name);
        ConfigData data = ConfigData.fromCurrent();
        try {
            Files.writeString(file, GSON.toJson(data), StandardCharsets.UTF_8);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean loadConfig(String name) {
        Path file = getConfigFile(name);
        if (!Files.exists(file)) return false;
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            ConfigData data = GSON.fromJson(json, ConfigData.class);
            if (data != null) {
                data.applyToCurrent();
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public static void openConfigDir() {
        Util.getOperatingSystem().open(getConfigDir().toFile());
    }

    public static class ConfigData {
        public boolean hudEnabled = true;
        public boolean showWatermark = true;
        public boolean showCoords = true;
        public boolean showArmor = true;
        public boolean showEffects = true;
        public boolean showCooldowns = true;
        public boolean showSaturation = true;
        public boolean showHotkeys = true;
        public boolean showKeystrokes = true;
        public boolean showTargetHud = true;
        public boolean showFriendsHud = true;
        public boolean showWaypointsHud = true;

        public boolean customBlockOutline = true;
        public int blockOutlineColor = 0xFF7C4DFF;
        public boolean fullbrightEnabled = false;
        public int timeMode = 0;

        public boolean particlesEnabled = true;
        public float particleSize = 0.18f;
        public float particleSpeed = 1.0f;
        public boolean killEffectEnabled = true;

        public boolean fpsOptimizationEnabled = true;
        public boolean reduceParticles = true;
        public boolean disableEntityShadows = true;
        public boolean fastClouds = true;
        public double entityDistanceScale = 0.75;

        public List<String> friends = new ArrayList<>();
        public List<WaypointManager.Waypoint> waypoints = new ArrayList<>();

        public static ConfigData fromCurrent() {
            ConfigData d = new ConfigData();
            d.hudEnabled = ClientConfig.hudEnabled;
            d.showWatermark = ClientConfig.showWatermark;
            d.showCoords = ClientConfig.showCoords;
            d.showArmor = ClientConfig.showArmor;
            d.showEffects = ClientConfig.showEffects;
            d.showCooldowns = ClientConfig.showCooldowns;
            d.showSaturation = ClientConfig.showSaturation;
            d.showHotkeys = ClientConfig.showHotkeys;
            d.showKeystrokes = ClientConfig.showKeystrokes;
            d.showTargetHud = ClientConfig.showTargetHud;
            d.showFriendsHud = ClientConfig.showFriendsHud;
            d.showWaypointsHud = ClientConfig.showWaypointsHud;

            d.customBlockOutline = ClientConfig.customBlockOutline;
            d.blockOutlineColor = ClientConfig.blockOutlineColor;
            d.fullbrightEnabled = ClientConfig.fullbrightEnabled;
            d.timeMode = ClientConfig.timeMode;

            d.particlesEnabled = ClientConfig.particlesEnabled;
            d.particleSize = ClientConfig.particleSize;
            d.particleSpeed = ClientConfig.particleSpeed;
            d.killEffectEnabled = ClientConfig.killEffectEnabled;

            d.fpsOptimizationEnabled = ClientConfig.fpsOptimizationEnabled;
            d.reduceParticles = ClientConfig.reduceParticles;
            d.disableEntityShadows = ClientConfig.disableEntityShadows;
            d.fastClouds = ClientConfig.fastClouds;
            d.entityDistanceScale = ClientConfig.entityDistanceScale;

            d.friends = new ArrayList<>(ClientConfig.friends);
            d.waypoints = new ArrayList<>(ClientConfig.waypoints);
            return d;
        }

        public void applyToCurrent() {
            ClientConfig.hudEnabled = this.hudEnabled;
            ClientConfig.showWatermark = this.showWatermark;
            ClientConfig.showCoords = this.showCoords;
            ClientConfig.showArmor = this.showArmor;
            ClientConfig.showEffects = this.showEffects;
            ClientConfig.showCooldowns = this.showCooldowns;
            ClientConfig.showSaturation = this.showSaturation;
            ClientConfig.showHotkeys = this.showHotkeys;
            ClientConfig.showKeystrokes = this.showKeystrokes;
            ClientConfig.showTargetHud = this.showTargetHud;
            ClientConfig.showFriendsHud = this.showFriendsHud;
            ClientConfig.showWaypointsHud = this.showWaypointsHud;

            ClientConfig.customBlockOutline = this.customBlockOutline;
            ClientConfig.blockOutlineColor = this.blockOutlineColor;
            ClientConfig.fullbrightEnabled = this.fullbrightEnabled;
            ClientConfig.timeMode = this.timeMode;

            ClientConfig.particlesEnabled = this.particlesEnabled;
            ClientConfig.particleSize = this.particleSize > 0.01f ? this.particleSize : 0.18f;
            ClientConfig.particleSpeed = this.particleSpeed > 0.1f ? this.particleSpeed : 1.0f;
            ClientConfig.killEffectEnabled = this.killEffectEnabled;

            ClientConfig.fpsOptimizationEnabled = this.fpsOptimizationEnabled;
            ClientConfig.reduceParticles = this.reduceParticles;
            ClientConfig.disableEntityShadows = this.disableEntityShadows;
            ClientConfig.fastClouds = this.fastClouds;
            ClientConfig.entityDistanceScale = this.entityDistanceScale;

            ClientConfig.friends = this.friends == null ? new ArrayList<>() : new ArrayList<>(this.friends);
            ClientConfig.waypoints = this.waypoints == null ? new ArrayList<>() : new ArrayList<>(this.waypoints);
        }
    }
}
