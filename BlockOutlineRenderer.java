package com.liteclient.render;

import com.liteclient.ClientConfig;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;

public class BlockOutlineRenderer {
    public static boolean onBeforeBlockOutline(WorldRenderContext context, HitResult hitResult) {
        if (!ClientConfig.customBlockOutline) return true;
        if (!(hitResult instanceof BlockHitResult blockHit) || context.world() == null) return true;

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return true;

        BlockPos pos = blockHit.getBlockPos();
        BlockState state = context.world().getBlockState(pos);
        if (state.isAir()) return true;

        VoxelShape shape = state.getOutlineShape(context.world(), pos, ShapeContext.of(mc.player));
        if (shape.isEmpty()) return true;

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        if (matrices == null || consumers == null) return true;

        Vec3d camPos = context.camera().getPos();
        double ox = pos.getX() - camPos.x;
        double oy = pos.getY() - camPos.y;
        double oz = pos.getZ() - camPos.z;

        VertexConsumer vc = consumers.getBuffer(RenderLayer.getLines());
        VertexRendering.drawOutline(matrices, vc, shape, ox, oy, oz, ClientConfig.blockOutlineColor);

        return false;
    }
}
