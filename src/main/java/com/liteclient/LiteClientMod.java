package com.liteclient;

import com.liteclient.command.ChatCommandHandler;
import com.liteclient.config.ConfigManager;
import com.liteclient.config.WaypointManager;
import com.liteclient.gui.LiteClientScreen;
import com.liteclient.hud.HudRenderer;
import com.liteclient.opt.FpsOptimizer;
import com.liteclient.opt.VisualTweaks;
import com.liteclient.render.BlockOutlineRenderer;
import com.liteclient.render.ParticleEffectsManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public class LiteClientMod implements ClientModInitializer {
    public static final String MOD_NAME = "Lite Client";

    private static KeyBinding openMenuKey;
    private static KeyBinding addWaypointKey;
    private static KeyBinding toggleHudKey;
    private static KeyBinding toggleFpsOptKey;
    private static KeyBinding toggleOutlineKey;
    private static KeyBinding toggleFullbrightKey;
    private static KeyBinding cycleTimeKey;

    @Override
    public void onInitializeClient() {
        ConfigManager.loadConfig("default");

        openMenuKey = register("key.liteclient.open_menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        addWaypointKey = register("key.liteclient.add_waypoint", GLFW.GLFW_KEY_V);
        toggleHudKey = register("key.liteclient.toggle_hud", GLFW.GLFW_KEY_H);
        toggleFpsOptKey = register("key.liteclient.toggle_fps_opt", GLFW.GLFW_KEY_O);
        toggleOutlineKey = register("key.liteclient.toggle_outline", GLFW.GLFW_KEY_B);
        toggleFullbrightKey = register("key.liteclient.toggle_fullbright", GLFW.GLFW_KEY_G);
        cycleTimeKey = register("key.liteclient.cycle_time", GLFW.GLFW_KEY_T);

        ClientSendMessageEvents.ALLOW_CHAT.register(ChatCommandHandler::onSendChat);
        HudRenderCallback.EVENT.register(HudRenderer::render);
        WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register(BlockOutlineRenderer::onBeforeBlockOutline);

        // Реєстрація кубічних партіклів і Kill Effect
        AttackEntityCallback.EVENT.register(ParticleEffectsManager::onAttackEntity);
        WorldRenderEvents.AFTER_TRANSLUCENT.register(ParticleEffectsManager::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            ParticleEffectsManager.tick(client);

            while (openMenuKey.wasPressed()) {
                client.setScreen(new LiteClientScreen(client.currentScreen));
            }

            while (addWaypointKey.wasPressed()) {
                BlockPos pos = client.player.getBlockPos();
                HitResult hit = client.crosshairTarget;
                if (hit instanceof BlockHitResult bhr) {
                    pos = bhr.getBlockPos();
                }
                WaypointManager.Waypoint wp = WaypointManager.add(null, pos.getX(), pos.getY(), pos.getZ());
                ConfigManager.saveConfig("default");
                client.player.sendMessage(Text.literal(
                        "§dLite Client §7» Мітка §b" + wp.name + " §f[" + wp.x + ", " + wp.y + ", " + wp.z + "]"), false);
            }

            while (toggleHudKey.wasPressed()) {
                ClientConfig.hudEnabled = !ClientConfig.hudEnabled;
                notify(client, "HUD", ClientConfig.hudEnabled);
            }

            while (toggleFpsOptKey.wasPressed()) {
                ClientConfig.fpsOptimizationEnabled = !ClientConfig.fpsOptimizationEnabled;
                FpsOptimizer.apply(client);
                notify(client, "FPS Optimization", ClientConfig.fpsOptimizationEnabled);
            }

            while (toggleOutlineKey.wasPressed()) {
                ClientConfig.customBlockOutline = !ClientConfig.customBlockOutline;
                notify(client, "Block Outline", ClientConfig.customBlockOutline);
            }

            while (toggleFullbrightKey.wasPressed()) {
                ClientConfig.fullbrightEnabled = !ClientConfig.fullbrightEnabled;
                VisualTweaks.applyFullbright(client);
                notify(client, "Fullbright", ClientConfig.fullbrightEnabled);
            }

            while (cycleTimeKey.wasPressed()) {
                ClientConfig.timeMode = (ClientConfig.timeMode + 1) % 4;
                client.player.sendMessage(Text.literal(
                        "§dLite Client §7» Time Changer: §b" + ClientConfig.getTimeModeLabel()), true);
            }

            VisualTweaks.applyTimeOverride(client);
        });

        ClientTickEvents.START_CLIENT_TICK.register(FpsOptimizer::applyOnceOnReady);
    }

    private static KeyBinding register(String translationKey, int keyCode) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                translationKey,
                InputUtil.Type.KEYSYM,
                keyCode,
                "category.liteclient"
        ));
    }

    private static void notify(net.minecraft.client.MinecraftClient client, String feature, boolean state) {
        client.player.sendMessage(Text.literal(
                "§dLite Client §7» " + feature + " " + (state ? "§aON" : "§cOFF")), true);
    }
}
