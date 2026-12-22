package com.liteclient.gui;

import com.liteclient.ClientConfig;
import com.liteclient.LiteClientMod;
import com.liteclient.config.ConfigManager;
import com.liteclient.hud.RenderUtils;
import com.liteclient.opt.FpsOptimizer;
import com.liteclient.opt.VisualTweaks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class LiteClientScreen extends Screen {
    private final Screen parent;
    private int panelX;
    private int panelY;
    private final int panelW = 340;
    private final int panelH = 346;

    public LiteClientScreen(Screen parent) {
        super(Text.literal(LiteClientMod.MOD_NAME));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.panelX = (this.width - panelW) / 2;
        this.panelY = (this.height - panelH) / 2;

        int col1 = panelX + 16;
        int col2 = panelX + 176;
        int btnW = 148;
        int btnH = 20;
        int step = 24;
        int startY = panelY + 34;

        // Ліва колонка: HUD модулі
        addToggle(col1, startY, btnW, btnH, "Watermark", () -> ClientConfig.showWatermark,
                () -> ClientConfig.showWatermark = !ClientConfig.showWatermark);
        addToggle(col1, startY + step, btnW, btnH, "Coordinates", () -> ClientConfig.showCoords,
                () -> ClientConfig.showCoords = !ClientConfig.showCoords);
        addToggle(col1, startY + step * 2, btnW, btnH, "Armor HUD", () -> ClientConfig.showArmor,
                () -> ClientConfig.showArmor = !ClientConfig.showArmor);
        addToggle(col1, startY + step * 3, btnW, btnH, "Effects HUD", () -> ClientConfig.showEffects,
                () -> ClientConfig.showEffects = !ClientConfig.showEffects);
        addToggle(col1, startY + step * 4, btnW, btnH, "Cooldowns HUD", () -> ClientConfig.showCooldowns,
                () -> ClientConfig.showCooldowns = !ClientConfig.showCooldowns);
        addToggle(col1, startY + step * 5, btnW, btnH, "Saturation HUD", () -> ClientConfig.showSaturation,
                () -> ClientConfig.showSaturation = !ClientConfig.showSaturation);
        addToggle(col1, startY + step * 6, btnW, btnH, "HotKeys HUD", () -> ClientConfig.showHotkeys,
                () -> ClientConfig.showHotkeys = !ClientConfig.showHotkeys);
        addToggle(col1, startY + step * 7, btnW, btnH, "Friends HUD", () -> ClientConfig.showFriendsHud,
                () -> ClientConfig.showFriendsHud = !ClientConfig.showFriendsHud);
        addToggle(col1, startY + step * 8, btnW, btnH, "Waypoints HUD", () -> ClientConfig.showWaypointsHud,
                () -> ClientConfig.showWaypointsHud = !ClientConfig.showWaypointsHud);
        addToggle(col1, startY + step * 9, btnW, btnH, "Particles (Cubes)", () -> ClientConfig.particlesEnabled,
                () -> ClientConfig.particlesEnabled = !ClientConfig.particlesEnabled);
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(String.format("Cube Size: %.2f", ClientConfig.particleSize)),
                btn -> {
                    ClientConfig.cycleParticleSize();
                    btn.setMessage(Text.literal(String.format("Cube Size: %.2f", ClientConfig.particleSize)));
                }
        ).dimensions(col1, startY + step * 10, btnW, btnH).build());

        // Права колонка: Візуал, Kill Effect, FPS, Config
        addToggle(col2, startY, btnW, btnH, "HUD Master", () -> ClientConfig.hudEnabled,
                () -> ClientConfig.hudEnabled = !ClientConfig.hudEnabled);
        addToggle(col2, startY + step, btnW, btnH, "Keystrokes", () -> ClientConfig.showKeystrokes,
                () -> ClientConfig.showKeystrokes = !ClientConfig.showKeystrokes);
        addToggle(col2, startY + step * 2, btnW, btnH, "Target HUD", () -> ClientConfig.showTargetHud,
                () -> ClientConfig.showTargetHud = !ClientConfig.showTargetHud);
        addToggle(col2, startY + step * 3, btnW, btnH, "Block Outline", () -> ClientConfig.customBlockOutline,
                () -> ClientConfig.customBlockOutline = !ClientConfig.customBlockOutline);
        addToggle(col2, startY + step * 4, btnW, btnH, "Fullbright", () -> ClientConfig.fullbrightEnabled,
                () -> {
                    ClientConfig.fullbrightEnabled = !ClientConfig.fullbrightEnabled;
                    if (this.client != null) VisualTweaks.applyFullbright(this.client);
                });
        addToggle(col2, startY + step * 5, btnW, btnH, "FPS Optimization", () -> ClientConfig.fpsOptimizationEnabled,
                () -> {
                    ClientConfig.fpsOptimizationEnabled = !ClientConfig.fpsOptimizationEnabled;
                    if (this.client != null) FpsOptimizer.apply(this.client);
                });

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Time: " + ClientConfig.getTimeModeLabel()),
                btn -> {
                    ClientConfig.timeMode = (ClientConfig.timeMode + 1) % 4;
                    btn.setMessage(Text.literal("Time: " + ClientConfig.getTimeModeLabel()));
                }
        ).dimensions(col2, startY + step * 6, btnW, btnH).build());

        addToggle(col2, startY + step * 7, btnW, btnH, "Kill Effect", () -> ClientConfig.killEffectEnabled,
                () -> ClientConfig.killEffectEnabled = !ClientConfig.killEffectEnabled);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(String.format("Cube Speed: %.1fx", ClientConfig.particleSpeed)),
                btn -> {
                    ClientConfig.cycleParticleSpeed();
                    btn.setMessage(Text.literal(String.format("Cube Speed: %.1fx", ClientConfig.particleSpeed)));
                }
        ).dimensions(col2, startY + step * 8, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Open Config Folder"),
                btn -> ConfigManager.openConfigDir()
        ).dimensions(col2, startY + step * 9, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Save Config"),
                btn -> {
                    boolean ok = ConfigManager.saveConfig("default");
                    btn.setMessage(Text.literal(ok ? "§aSaved!" : "§cError"));
                }
        ).dimensions(col2, startY + step * 10, btnW, btnH).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Done"),
                btn -> close()
        ).dimensions(panelX + (panelW - 100) / 2, panelY + panelH - 30, 100, 20).build());
    }

    private void addToggle(int x, int y, int w, int h, String label, BooleanSupplier getter, Runnable toggler) {
        this.addDrawableChild(ButtonWidget.builder(
                formatToggleText(label, getter.getAsBoolean()),
                btn -> {
                    toggler.run();
                    btn.setMessage(formatToggleText(label, getter.getAsBoolean()));
                }
        ).dimensions(x, y, w, h).build());
    }

    private Text formatToggleText(String label, boolean state) {
        return Text.literal(label + ": " + (state ? "§aON" : "§cOFF"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        RenderUtils.drawCard(context, panelX, panelY, panelW, panelH);

        String title = LiteClientMod.MOD_NAME + "  —  Settings (Right Shift)";
        int tw = this.textRenderer.getWidth(title);
        context.drawTextWithShadow(this.textRenderer, title,
                panelX + (panelW - tw) / 2, panelY + 13, ClientConfig.textColor);

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
