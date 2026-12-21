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
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.List;

public final class EspRenderer {

    private EspRenderer() {}

    public static void render(WorldRenderContext context) {
        if (!EspConfig.storageEspEnabled && !EspConfig.playerEspEnabled && !EspConfig.oreEspEnabled) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null) {
            return;
        }

        PoseStack poseStack = context.matrices();
        MultiBufferSource consumers = context.consumers();
        if (poseStack == null || consumers == null) {
            return;
        }

        Vec3 camPos = context.worldState().cameraRenderState.pos;
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        VertexConsumer buffer = consumers.getBuffer(EspRenderTypes.ESP_FILLED);
        Matrix4f matrix = poseStack.last().pose();

        // 1. Chest & Shulker ESP (quét quanh camera khi bật FreeCam)
        if (EspConfig.storageEspEnabled) {
            ChunkPos center = FreeCamController.getAnchorChunk(mc.player.blockPosition());
            renderStorageEsp(level, center, matrix, buffer);
        }

        // 2. Player ESP (hiện thêm hộp xanh ngọc tại thân thật khi bật FreeCam)
        if (EspConfig.playerEspEnabled) {
            renderPlayerEsp(mc, level, matrix, buffer);
        }

        // 3. Ore ESP
        if (EspConfig.oreEspEnabled) {
            renderOreEsp(matrix, buffer);
        }

        poseStack.popPose();

        // Đẩy batch render ngay lập tức cho RenderType tùy chỉnh
        if (consumers instanceof MultiBufferSource.BufferSource bufferSource) {
            bufferSource.endBatch(EspRenderTypes.ESP_FILLED);
        }
    }

    private static void renderStorageEsp(ClientLevel level, ChunkPos center, Matrix4f matrix, VertexConsumer buffer) {
        int radius = EspConfig.storageChunkRadius;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                LevelChunk chunk = level.getChunkSource().getChunk(center.x + dx, center.z + dz, ChunkStatus.FULL, false);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    float[] color = matchStorageColor(be);
                    if (color != null) {
                        BlockPos pos = be.getBlockPos();
                        drawFilledBox(
                                matrix, buffer,
                                pos.getX() + 0.05f, pos.getY() + 0.05f, pos.getZ() + 0.05f,
                                pos.getX() + 0.95f, pos.getY() + 0.95f, pos.getZ() + 0.95f,
                                color
                        );
                    }
                }
            }
        }
    }

    private static float[] matchStorageColor(BlockEntity be) {
        if (be instanceof ShulkerBoxBlockEntity) {
            return EspConfig.COLOR_SHULKER;
        }
        if (be instanceof TrappedChestBlockEntity) {
            return EspConfig.COLOR_TRAPPED_CHEST;
        }
        if (be instanceof ChestBlockEntity) {
            return EspConfig.COLOR_CHEST;
        }
        if (be instanceof EnderChestBlockEntity) {
            return EspConfig.COLOR_ENDER_CHEST;
        }
        if (be instanceof BarrelBlockEntity) {
            return EspConfig.COLOR_BARREL;
        }
        return null;
    }

    private static void renderPlayerEsp(Minecraft mc, ClientLevel level, Matrix4f matrix, VertexConsumer buffer) {
        for (AbstractClientPlayer other : level.players()) {
            if (other.isRemoved()) {
                continue;
            }
            float[] color;
            if (other == mc.player) {
                if (!FreeCamController.isEnabled()) {
                    continue;
                }
                color = EspConfig.COLOR_SELF_FREECAM;
            } else {
                color = EspConfig.COLOR_PLAYER;
            }
            AABB box = other.getBoundingBox();
            drawFilledBox(
                    matrix, buffer,
                    (float) box.minX, (float) box.minY, (float) box.minZ,
                    (float) box.maxX, (float) box.maxY, (float) box.maxZ,
                    color
            );
        }
    }

    private static void renderOreEsp(Matrix4f matrix, VertexConsumer buffer) {
        for (List<OreScanner.OreEntry> entries : OreScanner.getCachedOres().values()) {
            for (OreScanner.OreEntry entry : entries) {
                BlockPos pos = entry.pos();
                drawFilledBox(
                        matrix, buffer,
                        pos.getX() + 0.08f, pos.getY() + 0.08f, pos.getZ() + 0.08f,
                        pos.getX() + 0.92f, pos.getY() + 0.92f, pos.getZ() + 0.92f,
                        entry.color()
                );
            }
        }
    }

    private static void drawFilledBox(
            Matrix4f m, VertexConsumer vc,
            float x1, float y1, float z1,
            float x2, float y2, float z2,
            float[] rgba
    ) {
        float r = rgba[0], g = rgba[1], b = rgba[2], a = rgba[3];

        // Mặt đáy (Y-)
        quad(m, vc, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, r, g, b, a);
        // Mặt đỉnh (Y+)
        quad(m, vc, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1, r, g, b, a);
        // Mặt Bắc (Z-)
        quad(m, vc, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, r, g, b, a);
        // Mặt Nam (Z+)
        quad(m, vc, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2, r, g, b, a);
        // Mặt Tây (X-)
        quad(m, vc, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1, r, g, b, a);
        // Mặt Đông (X+)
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
