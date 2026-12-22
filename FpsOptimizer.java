package com.liteclient.opt;

import com.liteclient.ClientConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.particle.ParticlesMode;

public class FpsOptimizer {
    private static boolean appliedOnce = false;

    private static ParticlesMode prevParticles;
    private static Boolean prevEntityShadows;
    private static CloudRenderMode prevCloudMode;
    private static Double prevEntityDistance;

    public static void applyOnceOnReady(MinecraftClient client) {
        if (appliedOnce || client.options == null) return;
        appliedOnce = true;
        if (ClientConfig.fpsOptimizationEnabled) {
            apply(client);
        }
    }

    public static void apply(MinecraftClient client) {
        if (client.options == null) return;

        if (ClientConfig.fpsOptimizationEnabled) {
            if (prevParticles == null) prevParticles = client.options.getParticles().getValue();
            if (prevEntityShadows == null) prevEntityShadows = client.options.getEntityShadows().getValue();
            if (prevCloudMode == null) prevCloudMode = client.options.getCloudRenderMode().getValue();
            if (prevEntityDistance == null) prevEntityDistance = client.options.getEntityDistanceScaling().getValue();

            if (ClientConfig.reduceParticles) {
                client.options.getParticles().setValue(ParticlesMode.DECREASED);
            }
            if (ClientConfig.disableEntityShadows) {
                client.options.getEntityShadows().setValue(false);
            }
            if (ClientConfig.fastClouds) {
                client.options.getCloudRenderMode().setValue(CloudRenderMode.FAST);
            }
            client.options.getEntityDistanceScaling().setValue(ClientConfig.entityDistanceScale);
        } else {
            if (prevParticles != null) client.options.getParticles().setValue(prevParticles);
            if (prevEntityShadows != null) client.options.getEntityShadows().setValue(prevEntityShadows);
            if (prevCloudMode != null) client.options.getCloudRenderMode().setValue(prevCloudMode);
            if (prevEntityDistance != null) client.options.getEntityDistanceScaling().setValue(prevEntityDistance);
        }
    }
}
