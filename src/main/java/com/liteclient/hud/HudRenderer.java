package com.liteclient.hud;

import com.liteclient.ClientConfig;
import com.liteclient.LiteClientMod;
import com.liteclient.config.FriendManager;
import com.liteclient.config.WaypointManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class HudRenderer {
    private static final Item[] TRACKED_COOLDOWN_ITEMS = {
            Items.ENDER_PEARL,
            Items.CHORUS_FRUIT,
            Items.SHIELD,
            Items.WIND_CHARGE
    };

    public static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        if (!ClientConfig.hudEnabled) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        TextRenderer font = mc.textRenderer;
        int screenW = mc.getWindow().getScaledWidth();
        int screenH = mc.getWindow().getScaledHeight();

        if (ClientConfig.showWatermark) {
            renderWatermark(ctx, mc, font, 8, 8);
        }
        if (ClientConfig.showKeystrokes) {
            renderKeystrokes(ctx, mc, font, 8, 34);
        }
        if (ClientConfig.showHotkeys) {
            renderHotkeys(ctx, font, 8, 102);
        }
        if (ClientConfig.showFriendsHud) {
            renderFriendsHud(ctx, font, 8, 192);
        }
        if (ClientConfig.showWaypointsHud) {
            renderWaypointsHud(ctx, mc, font, screenW - 8, 90);
        }
        if (ClientConfig.showCoords) {
            renderCoords(ctx, mc, font, 8, screenH - 28);
        }
        if (ClientConfig.showSaturation) {
            renderSaturation(ctx, mc, font, 8, screenH - 52);
        }
        if (ClientConfig.showArmor) {
            renderArmor(ctx, mc, font, screenW / 2 + 12, screenH - 58);
        }
        if (ClientConfig.showEffects) {
            renderEffects(ctx, mc, font, screenW - 8, 8);
        }
        if (ClientConfig.showCooldowns) {
            renderCooldowns(ctx, mc, font, screenW - 8, screenH - 30);
        }
        if (ClientConfig.showTargetHud) {
            renderTargetHud(ctx, mc, font, screenW / 2 + 16, screenH / 2 + 16);
        }
    }

    private static void renderWatermark(DrawContext ctx, MinecraftClient mc, TextRenderer font, int x, int y) {
        int ping = 0;
        if (mc.getNetworkHandler() != null && mc.player != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        String optTag = ClientConfig.fpsOptimizationEnabled ? "  |  OPT" : "";
        String text = LiteClientMod.MOD_NAME + "  |  " + mc.getCurrentFps() + " FPS  |  " + ping + " ms" + optTag;
        int w = font.getWidth(text) + 14;
        RenderUtils.drawCard(ctx, x, y, w, 20);
        ctx.drawTextWithShadow(font, text, x + 7, y + 6, ClientConfig.textColor);
    }

    private static void renderCoords(DrawContext ctx, MinecraftClient mc, TextRenderer font, int x, int y) {
        Direction dir = mc.player.getHorizontalFacing();
        String text = String.format("XYZ  %d, %d, %d  [%s]",
                mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ(),
                dir.asString().toUpperCase());
        int w = font.getWidth(text) + 14;
        RenderUtils.drawCard(ctx, x, y, w, 20);
        ctx.drawTextWithShadow(font, text, x + 7, y + 6, ClientConfig.textColor);
    }

    private static void renderSaturation(DrawContext ctx, MinecraftClient mc, TextRenderer font, int x, int y) {
        float sat = mc.player.getHungerManager().getSaturationLevel();
        int food = mc.player.getHungerManager().getFoodLevel();
        String text = String.format("SAT  %.1f  |  FOOD %d", sat, food);
        int w = font.getWidth(text) + 14;
        RenderUtils.drawCard(ctx, x, y, w, 20);
        ctx.drawTextWithShadow(font, text, x + 7, y + 6, ClientConfig.saturationColor);
    }

    private static void renderHotkeys(DrawContext ctx, TextRenderer font, int x, int y) {
        List<String> lines = new ArrayList<>();
        lines.add("Menu          [RSHIFT]");
        lines.add("Waypoint      [V]");
        lines.add("Block Outline [B] " + (ClientConfig.customBlockOutline ? "ON" : "OFF"));
        lines.add("FPS Opt       [O] " + (ClientConfig.fpsOptimizationEnabled ? "ON" : "OFF"));
        lines.add("Fullbright    [G] " + (ClientConfig.fullbrightEnabled ? "ON" : "OFF"));
        lines.add("Time          [T] " + ClientConfig.getTimeModeLabel());

        int maxW = font.getWidth("HotKeys");
        for (String line : lines) {
            maxW = Math.max(maxW, font.getWidth(line));
        }
        int w = maxW + 14;
        int h = 16 + lines.size() * 11;

        RenderUtils.drawCard(ctx, x, y, w, h);
        ctx.drawTextWithShadow(font, "HotKeys", x + 7, y + 4, ClientConfig.accentEnd);
        int curY = y + 15;
        for (String line : lines) {
            ctx.drawTextWithShadow(font, line, x + 7, curY, ClientConfig.mutedTextColor);
            curY += 11;
        }
    }

    private static void renderFriendsHud(DrawContext ctx, TextRenderer font, int x, int y) {
        List<String> friends = FriendManager.getFriends();
        if (friends.isEmpty()) return;

        int shown = Math.min(friends.size(), 5);
        String header = "Friends (" + friends.size() + ")";
        int maxW = font.getWidth(header);
        for (int i = 0; i < shown; i++) {
            maxW = Math.max(maxW, font.getWidth(friends.get(i)));
        }
        int w = maxW + 14;
        int h = 16 + shown * 11;

        RenderUtils.drawCard(ctx, x, y, w, h);
        ctx.drawTextWithShadow(font, header, x + 7, y + 4, ClientConfig.friendColor);
        int curY = y + 15;
        for (int i = 0; i < shown; i++) {
            ctx.drawTextWithShadow(font, friends.get(i), x + 7, curY, ClientConfig.textColor);
            curY += 11;
        }
    }

    private static void renderWaypointsHud(DrawContext ctx, MinecraftClient mc, TextRenderer font, int rightX, int y) {
        List<WaypointManager.Waypoint> wps = WaypointManager.getWaypoints();
        if (wps.isEmpty()) return;

        BlockPos playerPos = mc.player.getBlockPos();
        int shown = Math.min(wps.size(), 5);
        String header = "Waypoints (" + wps.size() + ")";
        List<String> rows = new ArrayList<>();
        int maxW = font.getWidth(header);

        for (int i = 0; i < shown; i++) {
            WaypointManager.Waypoint wp = wps.get(i);
            int dist = (int) Math.round(wp.distanceTo(playerPos));
            String row = String.format("%s [%d,%d,%d] %dm", wp.name, wp.x, wp.y, wp.z, dist);
            rows.add(row);
            maxW = Math.max(maxW, font.getWidth(row));
        }

        int w = maxW + 14;
        int h = 16 + rows.size() * 11;
        int x = rightX - w;

        RenderUtils.drawCard(ctx, x, y, w, h);
        ctx.drawTextWithShadow(font, header, x + 7, y + 4, ClientConfig.waypointColor);
        int curY = y + 15;
        for (String row : rows) {
            ctx.drawTextWithShadow(font, row, x + 7, curY, ClientConfig.textColor);
            curY += 11;
        }
    }

    private static void renderArmor(DrawContext ctx, MinecraftClient mc, TextRenderer font, int x, int y) {
        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        };
        int offset = 0;
        for (EquipmentSlot slot : slots) {
            ItemStack stack = mc.player.getEquippedStack(slot);
            if (!stack.isEmpty()) {
                ctx.drawItem(stack, x + offset, y);
                ctx.drawStackOverlay(font, stack, x + offset, y);
                offset += 18;
            }
        }
    }

    private static void renderEffects(DrawContext ctx, MinecraftClient mc, TextRenderer font, int rightX, int y) {
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        int curY = y;
        for (StatusEffectInstance eff : effects) {
            int secs = eff.getDuration() / 20;
            String time = eff.isInfinite() ? "∞" : String.format("%d:%02d", secs / 60, secs % 60);
            String name = eff.getEffectType().value().getName().getString();
            String label = name + "  " + time;

            int w = font.getWidth(label) + 14;
            int h = 18;
            int x = rightX - w;

            RenderUtils.drawCard(ctx, x, curY, w, h);
            ctx.drawTextWithShadow(font, label, x + 7, curY + 5, ClientConfig.textColor);
            curY += h + 4;
        }
    }

    private static void renderCooldowns(DrawContext ctx, MinecraftClient mc, TextRenderer font, int rightX, int y) {
        float tickProgress = 0f;
        int curY = y;
        for (Item item : TRACKED_COOLDOWN_ITEMS) {
            ItemStack stack = new ItemStack(item);
            float progress = mc.player.getItemCooldownManager().getCooldownProgress(stack, tickProgress);
            if (progress > 0f) {
                int pct = Math.round(progress * 100f);
                String label = stack.getName().getString() + "  " + pct + "%";
                int w = font.getWidth(label) + 30;
                int h = 22;
                int x = rightX - w;

                RenderUtils.drawCard(ctx, x, curY, w, h);
                ctx.drawItem(stack, x + 4, curY + 3);
                ctx.drawTextWithShadow(font, label, x + 23, curY + 7, ClientConfig.textColor);
                curY -= h + 4;
            }
        }
    }

    private static void renderKeystrokes(DrawContext ctx, MinecraftClient mc, TextRenderer font, int x, int y) {
        int size = 20;
        int gap = 3;
        drawKey(ctx, font, "W", x + size + gap, y, size, size, mc.options.forwardKey.isPressed());
        drawKey(ctx, font, "A", x, y + size + gap, size, size, mc.options.leftKey.isPressed());
        drawKey(ctx, font, "S", x + size + gap, y + size + gap, size, size, mc.options.backKey.isPressed());
        drawKey(ctx, font, "D", x + (size + gap) * 2, y + size + gap, size, size, mc.options.rightKey.isPressed());
        drawKey(ctx, font, "SPACE", x, y + (size + gap) * 2, size * 3 + gap * 2, 16, mc.options.jumpKey.isPressed());
    }

    private static void drawKey(DrawContext ctx, TextRenderer font, String label,
                                int x, int y, int w, int h, boolean pressed) {
        int bg = pressed ? 0xCC7C4DFF : ClientConfig.backgroundColor;
        ctx.fill(x, y, x + w, y + h, bg);
        ctx.fill(x, y + h - 1, x + w, y + h, pressed ? ClientConfig.accentEnd : ClientConfig.borderColor);

        int tx = x + (w - font.getWidth(label)) / 2;
        int ty = y + (h - 8) / 2;
        ctx.drawTextWithShadow(font, label, tx, ty, ClientConfig.textColor);
    }

    private static void renderTargetHud(DrawContext ctx, MinecraftClient mc, TextRenderer font, int x, int y) {
        HitResult hit = mc.crosshairTarget;
        if (!(hit instanceof EntityHitResult entityHit)) return;

        Entity target = entityHit.getEntity();
        if (!(target instanceof LivingEntity living)) return;

        String rawName = living.getName().getString();
        boolean isFriend = FriendManager.contains(rawName);
        String name = isFriend ? rawName + " §a[FRIEND]" : rawName;

        float hp = Math.max(0f, living.getHealth());
        float maxHp = Math.max(1f, living.getMaxHealth());
        float ratio = Math.min(1f, hp / maxHp);
        double dist = mc.player.distanceTo(living);

        String hpText = String.format("%.1f / %.1f HP  (%.1fm)", hp, maxHp, dist);
        int width = Math.max(132, Math.max(font.getWidth(rawName + (isFriend ? " [FRIEND]" : "")), font.getWidth(hpText)) + 16);
        int height = 38;

        RenderUtils.drawCard(ctx, x, y, width, height);
        ctx.drawTextWithShadow(font, name, x + 8, y + 6, ClientConfig.textColor);
        ctx.drawTextWithShadow(font, hpText, x + 8, y + 17, ClientConfig.mutedTextColor);

        int barX = x + 8;
        int barY = y + 29;
        int barW = width - 16;
        int barH = 4;
        ctx.fill(barX, barY, barX + barW, barY + barH, 0x66000000);

        int fillW = Math.round(barW * ratio);
        int barColor = isFriend ? ClientConfig.friendColor
                : (ratio > 0.6f ? ClientConfig.healthGood
                : (ratio > 0.3f ? ClientConfig.healthMid : ClientConfig.healthLow));
        if (fillW > 0) {
            ctx.fill(barX, barY, barX + fillW, barY + barH, barColor);
        }
    }
}
