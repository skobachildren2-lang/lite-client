package com.liteclient.opt;

import com.liteclient.ClientConfig;
import net.minecraft.client.MinecraftClient;

public class VisualTweaks {
    private static Double prevGamma = null;

    public static void applyFullbright(MinecraftClient client) {
        if (client.options == null) return;

        if (ClientConfig.fullbrightEnabled) {
            if (prevGamma == null) {
                prevGamma = client.options.getGamma().getValue();
            }
            client.options.getGamma().setValue(1.0);
        } else if (prevGamma != null) {
            client.options.getGamma().setValue(prevGamma);
            prevGamma = null;
        }
    }

    public static void applyTimeOverride(MinecraftClient client) {
        if (client.world == null) return;
        long ticks = ClientConfig.getTimeOverrideTicks();
        if (ticks >= 0L) {
            client.world.getLevelProperties().setTimeOfDay(ticks);
        }
    }
}
