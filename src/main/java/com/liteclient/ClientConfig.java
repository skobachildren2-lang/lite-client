package com.liteclient;

import com.liteclient.config.WaypointManager;

import java.util.ArrayList;
import java.util.List;

public class ClientConfig {
    // Загальний стан HUD
    public static boolean hudEnabled = true;

    // Вкладка HUD
    public static boolean showWatermark = true;
    public static boolean showCoords = true;
    public static boolean showArmor = true;
    public static boolean showEffects = true;
    public static boolean showCooldowns = true;
    public static boolean showSaturation = true;
    public static boolean showHotkeys = true;
    public static boolean showKeystrokes = true;
    public static boolean showTargetHud = true;
    public static boolean showFriendsHud = true;
    public static boolean showWaypointsHud = true;

    // Візуальні модулі
    public static boolean customBlockOutline = true;
    public static int blockOutlineColor = 0xFF7C4DFF;
    public static boolean fullbrightEnabled = false;
    public static int timeMode = 0; // 0=Off, 1=Day, 2=Sunset, 3=Night

    // Particles (куби) & Kill Effect
    public static boolean particlesEnabled = true;
    public static float particleSize = 0.18f;   // 0.10, 0.18, 0.28, 0.40
    public static float particleSpeed = 1.0f;   // 0.5, 1.0, 1.5, 2.0
    public static boolean killEffectEnabled = true;

    // FPS Optimization
    public static boolean fpsOptimizationEnabled = true;
    public static boolean reduceParticles = true;
    public static boolean disableEntityShadows = true;
    public static boolean fastClouds = true;
    public static double entityDistanceScale = 0.75;

    // Друзі та локальні мітки
    public static List<String> friends = new ArrayList<>();
    public static List<WaypointManager.Waypoint> waypoints = new ArrayList<>();

    // Тема (ARGB)
    public static int backgroundColor = 0xAA0F111A;
    public static int borderColor     = 0x33FFFFFF;
    public static int accentStart     = 0xFF7C4DFF;
    public static int accentEnd       = 0xFF00E5FF;
    public static int textColor       = 0xFFF2F4F8;
    public static int mutedTextColor  = 0xFF9AA3B2;
    public static int healthGood      = 0xFF4ADE80;
    public static int healthMid       = 0xFFFACC15;
    public static int healthLow       = 0xFFF87171;
    public static int saturationColor = 0xFFFBBF24;
    public static int friendColor     = 0xFF4ADE80;
    public static int waypointColor   = 0xFF38BDF8;

    public static String getTimeModeLabel() {
        return switch (timeMode) {
            case 1 -> "Day";
            case 2 -> "Sunset";
            case 3 -> "Night";
            default -> "Off";
        };
    }

    public static long getTimeOverrideTicks() {
        return switch (timeMode) {
            case 1 -> 6000L;
            case 2 -> 12500L;
            case 3 -> 18000L;
            default -> -1L;
        };
    }

    public static void cycleParticleSize() {
        if (particleSize < 0.14f) particleSize = 0.18f;
        else if (particleSize < 0.23f) particleSize = 0.28f;
        else if (particleSize < 0.34f) particleSize = 0.40f;
        else particleSize = 0.10f;
    }

    public static void cycleParticleSpeed() {
        if (particleSpeed < 0.75f) particleSpeed = 1.0f;
        else if (particleSpeed < 1.25f) particleSpeed = 1.5f;
        else if (particleSpeed < 1.75f) particleSpeed = 2.0f;
        else particleSpeed = 0.5f;
    }
}
