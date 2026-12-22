package com.liteclient.render;

import com.liteclient.ClientConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Косметичні 3D-кубічні партікли та Kill Effect (тільки візуал на клієнті).
 * Палітра: неоновий фіолетовий (#7C4DFF), бірюзовий (#00E5FF) і маджента (#FF4081).
 */
public class ParticleEffectsManager {
    private static final int[] PALETTE = {
            0x7C4DFF, // Neon Violet
            0x00E5FF, // Cyber Cyan
            0xFF4081  // Pulse Pink
    };

    private static final Random RNG = new Random();
    private static final List<CubeParticle> CUBES = new ArrayList<>();

    // Остання атакована сутність для відстеження Kill Effect
    private static LivingEntity lastTarget = null;
    private static int targetTimerTicks = 0;

    private static class CubeParticle {
        double x, y, z;
        double vx, vy, vz;
        float size;
        int rgb;
        int age;
        int maxAge;

        CubeParticle(double x, double y, double z, double vx, double vy, double vz,
                     float size, int rgb, int maxAge) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.size = size;
            this.rgb = rgb;
            this.age = 0;
            this.maxAge = maxAge;
        }
    }

    public static ActionResult onAttackEntity(PlayerEntity player, World world, Hand hand,
                                              Entity entity, EntityHitResult hitResult) {
        if (world.isClient && entity instanceof LivingEntity living) {
            lastTarget = living;
            targetTimerTicks = 100; // 5 секунд

            if (ClientConfig.particlesEnabled) {
                spawnCubeBurst(living.getX(), living.getY() + living.getHeight() * 0.6, living.getZ(), 10, 0.14);
            }
        }
        return ActionResult.PASS;
    }

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            CUBES.clear();
            lastTarget = null;
            return;
        }

        // Відстеження Kill Effect на останній атакованій сутності
        if (lastTarget != null) {
            targetTimerTicks--;
            if (lastTarget.isDead() || lastTarget.getHealth() <= 0f) {
                if (ClientConfig.killEffectEnabled) {
                    triggerKillEffect(client, lastTarget);
                }
                lastTarget = null;
                targetTimerTicks = 0;
            } else if (targetTimerTicks <= 0 || lastTarget.isRemoved()) {
                lastTarget = null;
            }
        }

        // Легкі плаваючі куби навколо гравця
        if (ClientConfig.particlesEnabled && client.world.getTime() % 6 == 0 && CUBES.size() < 120) {
            double px = client.player.getX() + (RNG.nextDouble() - 0.5) * 6.0;
            double py = client.player.getY() + 0.5 + RNG.nextDouble() * 2.5;
            double pz = client.player.getZ() + (RNG.nextDouble() - 0.5) * 6.0;
            double spd = 0.02 * ClientConfig.particleSpeed;
            int rgb = PALETTE[RNG.nextInt(PALETTE.length)];
            CUBES.add(new CubeParticle(
                    px, py, pz,
                    (RNG.nextDouble() - 0.5) * spd,
                    0.015 * ClientConfig.particleSpeed + RNG.nextDouble() * spd,
                    (RNG.nextDouble() - 0.5) * spd,
                    ClientConfig.particleSize,
                    rgb,
                    45 + RNG.nextInt(25)
            ));
        }

        // Оновлення фізики кубів
        Iterator<CubeParticle> it = CUBES.iterator();
        while (it.hasNext()) {
            CubeParticle p = it.next();
            p.x += p.vx;
            p.y += p.vy;
            p.z += p.vz;
            p.vx *= 0.96;
            p.vz *= 0.96;
            p.age++;
            if (p.age >= p.maxAge) {
                it.remove();
            }
        }
    }

    private static void triggerKillEffect(MinecraftClient client, LivingEntity target) {
        double x = target.getX();
        double y = target.getY() + target.getHeight() * 0.5;
        double z = target.getZ();

        // Спіральний вибух неонових кубів
        spawnCubeBurst(x, y, z, 28, 0.24);

        // Додаткові ванільні іскри + чистий звук перемоги
        for (int i = 0; i < 18; i++) {
            double angle = (Math.PI * 2.0 / 18.0) * i;
            double r = 0.8;
            client.world.addParticle(
                    ParticleTypes.END_ROD,
                    x + Math.cos(angle) * r,
                    y,
                    z + Math.sin(angle) * r,
                    Math.cos(angle) * 0.08,
                    0.12,
                    Math.sin(angle) * 0.08
            );
        }

        client.world.playSound(
                client.player, x, y, z,
                SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                SoundCategory.PLAYERS, 0.9f, 1.35f
        );
    }

    private static void spawnCubeBurst(double x, double y, double z, int count, double basePower) {
        double speed = ClientConfig.particleSpeed;
        for (int i = 0; i < count; i++) {
            double angle = RNG.nextDouble() * Math.PI * 2.0;
            double power = (0.4 + RNG.nextDouble() * 0.8) * basePower * speed;
            double vx = Math.cos(angle) * power;
            double vy = (0.04 + RNG.nextDouble() * 0.14) * speed;
            double vz = Math.sin(angle) * power;
            int rgb = PALETTE[RNG.nextInt(PALETTE.length)];
            CUBES.add(new CubeParticle(
                    x, y, z, vx, vy, vz,
                    ClientConfig.particleSize * (0.85f + RNG.nextFloat() * 0.45f),
                    rgb,
                    28 + RNG.nextInt(22)
            ));
        }
    }

    public static void render(WorldRenderContext context) {
        if (CUBES.isEmpty() || context.matrixStack() == null || context.consumers() == null) return;

        Vec3d cam = context.camera().getPos();
        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        VertexConsumer vc = consumers.getBuffer(RenderLayer.getDebugFilledBox());

        for (CubeParticle p : CUBES) {
            float life = 1.0f - ((float) p.age / (float) p.maxAge);
            float half = (p.size * 0.5f) * Math.max(0.2f, life);

            float r = ((p.rgb >> 16) & 0xFF) / 255f;
            float g = ((p.rgb >> 8) & 0xFF) / 255f;
            float b = (p.rgb & 0xFF) / 255f;
            float a = Math.max(0.05f, life * 0.85f);

            double x1 = p.x - cam.x - half;
            double y1 = p.y - cam.y - half;
            double z1 = p.z - cam.z - half;
            double x2 = p.x - cam.x + half;
            double y2 = p.y - cam.y + half;
            double z2 = p.z - cam.z + half;

            VertexRendering.drawFilledBox(matrices, vc, x1, y1, z1, x2, y2, z2, r, g, b, a);
        }
    }
}
