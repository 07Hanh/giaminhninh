package com.anarchyesp.render;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.freecam.FreeCamController;
import com.anarchyesp.scanner.OreScanner;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.List;

public final class EspRenderer {

    private EspRenderer() {}

    public static void render(WorldRenderContext context) {
        if (!EspConfig.storageEspEnabled
                && !EspConfig.playerEspEnabled
                && !EspConfig.entityEspEnabled
                && !EspConfig.oreEspEnabled
                && !EspConfig.tracersEnabled) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) {
            return;
        }

        PoseStack poseStack = context.matrices() != null ? context.matrices() : new PoseStack();
        MultiBufferSource consumers = context.consumers();
        MultiBufferSource.BufferSource bufferSource = (consumers instanceof MultiBufferSource.BufferSource bs)
                ? bs
                : mc.renderBuffers().bufferSource();

        Vec3 camPos = context.worldState().cameraRenderState.pos;
        Vec3 lookVec = FreeCamController.isEnabled()
                ? FreeCamController.getLookVector()
                : mc.player.getLookAngle();
        Vec3 tracerOrigin = camPos.add(lookVec.scale(1.2));

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        VertexConsumer buffer = bufferSource.getBuffer(EspRenderTypes.ESP_FILLED);
        Matrix4f matrix = poseStack.last().pose();

        ChunkPos center = FreeCamController.getAnchorChunk(mc.player.blockPosition());

        if (EspConfig.storageEspEnabled || (EspConfig.tracersEnabled && EspConfig.tracerShulkers)) {
            renderStorageEsp(level, center, matrix, buffer, tracerOrigin);
        }

        if (EspConfig.playerEspEnabled || (EspConfig.tracersEnabled && EspConfig.tracerPlayers)) {
            renderPlayerEsp(mc, level, matrix, buffer, tracerOrigin);
        }

        if (EspConfig.entityEspEnabled || (EspConfig.tracersEnabled && EspConfig.tracerCrystals)) {
            renderEntityEsp(level, matrix, buffer, tracerOrigin);
        }

        if (EspConfig.oreEspEnabled) {
            renderOreEsp(matrix, buffer);
        }

        poseStack.popPose();
        bufferSource.endBatch(EspRenderTypes.ESP_FILLED);
    }

    private static void renderStorageEsp(
            ClientLevel level, ChunkPos center, Matrix4f matrix, VertexConsumer buffer, Vec3 tracerOrigin
    ) {
        int radius = EspConfig.storageChunkRadius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(center.x + dx, center.z + dz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockPos pos = be.getBlockPos();
                    if (EspConfig.storageEspEnabled) {
                        float[] color = matchStorageColor(be);
                        if (color != null) {
                            drawOutlinedFilledBox(
                                    matrix, buffer,
                                    pos.getX() + 0.04f, pos.getY() + 0.04f, pos.getZ() + 0.04f,
                                    pos.getX() + 0.96f, pos.getY() + 0.96f, pos.getZ() + 0.96f,
                                    color
                            );
                        }
                    }
                    if (EspConfig.tracersEnabled && EspConfig.tracerShulkers && be instanceof ShulkerBoxBlockEntity) {
                        drawTracerBeam(
                                matrix, buffer,
                                tracerOrigin,
                                new Vec3(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5),
                                EspConfig.COLOR_SHULKER
                        );
                    }
                }
            }
        }
    }

    private static float[] matchStorageColor(BlockEntity be) {
        if (be instanceof ShulkerBoxBlockEntity) {
            return EspConfig.showShulkers ? EspConfig.COLOR_SHULKER : null;
        }
        if (be instanceof TrappedChestBlockEntity) {
            return EspConfig.showChests ? EspConfig.COLOR_TRAPPED_CHEST : null;
        }
        if (be instanceof ChestBlockEntity) {
            return EspConfig.showChests ? EspConfig.COLOR_CHEST : null;
        }
        if (be instanceof EnderChestBlockEntity) {
            return EspConfig.showEnderChests ? EspConfig.COLOR_ENDER_CHEST : null;
        }
        if (be instanceof BarrelBlockEntity) {
            return EspConfig.showBarrels ? EspConfig.COLOR_BARREL : null;
        }
        return null;
    }

    private static void renderPlayerEsp(
            Minecraft mc, ClientLevel level, Matrix4f matrix, VertexConsumer buffer, Vec3 tracerOrigin
    ) {
        for (AbstractClientPlayer other : level.players()) {
            if (other.isRemoved()) {
                continue;
            }
            boolean isSelf = (other == mc.player);
            if (isSelf && !FreeCamController.isEnabled()) {
                continue;
            }

            float[] color = isSelf ? EspConfig.COLOR_SELF_FREECAM : EspConfig.COLOR_PLAYER;
            if (EspConfig.playerEspEnabled) {
                AABB box = other.getBoundingBox();
                drawOutlinedFilledBox(
                        matrix, buffer,
                        (float) box.minX, (float) box.minY, (float) box.minZ,
                        (float) box.maxX, (float) box.maxY, (float) box.maxZ,
                        color
                );
            }
            if (!isSelf && EspConfig.tracersEnabled && EspConfig.tracerPlayers) {
                Vec3 target = new Vec3(other.getX(), other.getY() + other.getBbHeight() * 0.5, other.getZ());
                drawTracerBeam(matrix, buffer, tracerOrigin, target, EspConfig.COLOR_PLAYER);
            }
        }
    }

    private static void renderEntityEsp(
            ClientLevel level, Matrix4f matrix, VertexConsumer buffer, Vec3 tracerOrigin
    ) {
        for (Entity entity : level.entitiesForRendering()) {
            if (entity.isRemoved()) {
                continue;
            }
            float[] color = null;
            boolean isCrystal = entity instanceof EndCrystal;
            if (isCrystal && EspConfig.showEndCrystals) {
                color = EspConfig.COLOR_CRYSTAL;
            } else if (entity instanceof ItemEntity && EspConfig.showDroppedItems) {
                color = EspConfig.COLOR_ITEM;
            } else if (entity instanceof Monster && EspConfig.showHostileMobs) {
                color = EspConfig.COLOR_MOB;
            }

            if (EspConfig.entityEspEnabled && color != null) {
                AABB box = entity.getBoundingBox();
                drawOutlinedFilledBox(
                        matrix, buffer,
                        (float) box.minX, (float) box.minY, (float) box.minZ,
                        (float) box.maxX, (float) box.maxY, (float) box.maxZ,
                        color
                );
            }
            if (isCrystal && EspConfig.tracersEnabled && EspConfig.tracerCrystals) {
                Vec3 target = new Vec3(entity.getX(), entity.getY() + 1.0, entity.getZ());
                drawTracerBeam(matrix, buffer, tracerOrigin, target, EspConfig.COLOR_CRYSTAL);
            }
        }
    }

    private static void renderOreEsp(Matrix4f matrix, VertexConsumer buffer) {
        for (List<OreScanner.OreEntry> entries : OreScanner.getCachedOres().values()) {
            for (OreScanner.OreEntry entry : entries) {
                BlockPos pos = entry.pos();
                drawOutlinedFilledBox(
                        matrix, buffer,
                        pos.getX() + 0.06f, pos.getY() + 0.06f, pos.getZ() + 0.06f,
                        pos.getX() + 0.94f, pos.getY() + 0.94f, pos.getZ() + 0.94f,
                        entry.color()
                );
            }
        }
    }

    private static void drawTracerBeam(
            Matrix4f m, VertexConsumer vc, Vec3 start, Vec3 end, float[] rgba
    ) {
        Vec3 dir = end.subtract(start);
        if (dir.lengthSqr() < 0.01) {
            return;
        }
        Vec3 up = Math.abs(dir.normalize().y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
        Vec3 side1 = dir.cross(up).normalize().scale(0.012);
        Vec3 side2 = dir.cross(side1).normalize().scale(0.012);

        float r = rgba[0], g = rgba[1], b = rgba[2], a = 0.85f;
        quad(m, vc,
                (float) (start.x - side1.x), (float) (start.y - side1.y), (float) (start.z - side1.z),
                (float) (start.x + side1.x), (float) (start.y + side1.y), (float) (start.z + side1.z),
                (float) (end.x + side1.x), (float) (end.y + side1.y), (float) (end.z + side1.z),
                (float) (end.x - side1.x), (float) (end.y - side1.y), (float) (end.z - side1.z),
                r, g, b, a);
        quad(m, vc,
                (float) (start.x - side2.x), (float) (start.y - side2.y), (float) (start.z - side2.z),
                (float) (start.x + side2.x), (float) (start.y + side2.y), (float) (start.z + side2.z),
                (float) (end.x + side2.x), (float) (end.y + side2.y), (float) (end.z + side2.z),
                (float) (end.x - side2.x), (float) (end.y - side2.y), (float) (end.z - side2.z),
                r, g, b, a);
    }

    private static void drawOutlinedFilledBox(
            Matrix4f m, VertexConsumer vc,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float[] rgba
    ) {
        drawFilledBox(m, vc, x1, y1, z1, x2, y2, z2, rgba[0], rgba[1], rgba[2], rgba[3]);
        // Khung viền đậm sắc nét quanh hộp
        float t = 0.018f;
        float r = rgba[0], g = rgba[1], b = rgba[2], a = 0.92f;
        // 4 cạnh đáy
        drawFilledBox(m, vc, x1, y1, z1, x2, y1 + t, z1 + t, r, g, b, a);
        drawFilledBox(m, vc, x1, y1, z2 - t, x2, y1 + t, z2, r, g, b, a);
        drawFilledBox(m, vc, x1, y1, z1, x1 + t, y1 + t, z2, r, g, b, a);
        drawFilledBox(m, vc, x2 - t, y1, z1, x2, y1 + t, z2, r, g, b, a);
        // 4 cạnh đỉnh
        drawFilledBox(m, vc, x1, y2 - t, z1, x2, y2, z1 + t, r, g, b, a);
        drawFilledBox(m, vc, x1, y2 - t, z2 - t, x2, y2, z2, r, g, b, a);
        drawFilledBox(m, vc, x1, y2 - t, z1, x1 + t, y2, z2, r, g, b, a);
        drawFilledBox(m, vc, x2 - t, y2 - t, z1, x2, y2, z2, r, g, b, a);
        // 4 cạnh đứng
        drawFilledBox(m, vc, x1, y1, z1, x1 + t, y2, z1 + t, r, g, b, a);
        drawFilledBox(m, vc, x2 - t, y1, z1, x2, y2, z1 + t, r, g, b, a);
        drawFilledBox(m, vc, x1, y1, z2 - t, x1 + t, y2, z2, r, g, b, a);
        drawFilledBox(m, vc, x2 - t, y1, z2 - t, x2, y2, z2, r, g, b, a);
    }

    private static void drawFilledBox(
            Matrix4f m, VertexConsumer vc,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float r, float g, float b, float a
    ) {
        quad(m, vc, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a);
        quad(m, vc, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, r, g, b, a);
        quad(m, vc, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, r, g, b, a);
        quad(m, vc, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a);
        quad(m, vc, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, r, g, b, a);
        quad(m, vc, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, r, g, b, a);
    }

    private static void quad(
            Matrix4f m, VertexConsumer vc,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float x3, float y3, float z3,
            float x4, float y4, float z4,
            float r, float g, float b, float a
    ) {
        vc.addVertex(m, x1, y1, z1).setColor(r, g, b, a);
        vc.addVertex(m, x2, y2, z2).setColor(r, g, b, a);
        vc.addVertex(m, x3, y3, z3).setColor(r, g, b, a);
        vc.addVertex(m, x4, y4, z4).setColor(r, g, b, a);
    }
}
