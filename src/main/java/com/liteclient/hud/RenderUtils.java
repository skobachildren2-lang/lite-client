package com.liteclient.hud;

import com.liteclient.ClientConfig;
import net.minecraft.client.gui.DrawContext;

public class RenderUtils {
    public static void drawCard(DrawContext ctx, int x, int y, int width, int height) {
        ctx.fill(x, y, x + width, y + height, ClientConfig.backgroundColor);

        ctx.fill(x, y + height - 1, x + width, y + height, ClientConfig.borderColor);
        ctx.fill(x, y, x + 1, y + height, ClientConfig.borderColor);
        ctx.fill(x + width - 1, y, x + width, y + height, ClientConfig.borderColor);

        drawHorizontalGradient(ctx, x, y, width, 2, ClientConfig.accentStart, ClientConfig.accentEnd);
    }

    public static void drawHorizontalGradient(DrawContext ctx, int x, int y, int width, int height,
                                              int colorLeft, int colorRight) {
        for (int i = 0; i < width; i++) {
            float t = width <= 1 ? 0f : (float) i / (width - 1);
            int c = lerpColor(colorLeft, colorRight, t);
            ctx.fill(x + i, y, x + i + 1, y + height, c);
        }
    }

    public static int lerpColor(int a, int b, float t) {
        int aA = (a >>> 24) & 0xFF, aR = (a >>> 16) & 0xFF, aG = (a >>> 8) & 0xFF, aB = a & 0xFF;
        int bA = (b >>> 24) & 0xFF, bR = (b >>> 16) & 0xFF, bG = (b >>> 8) & 0xFF, bB = b & 0xFF;
        int oA = Math.round(aA + (bA - aA) * t);
        int oR = Math.round(aR + (bR - aR) * t);
        int oG = Math.round(aG + (bG - aG) * t);
        int oB = Math.round(aB + (bB - aB) * t);
        return (oA << 24) | (oR << 16) | (oG << 8) | oB;
    }
}
