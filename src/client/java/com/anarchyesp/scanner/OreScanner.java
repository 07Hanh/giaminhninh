package com.anarchyesp.scanner;

import com.anarchyesp.config.EspConfig;
import com.anarchyesp.freecam.FreeCamController;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public final class OreScanner {

    public record OreEntry(BlockPos pos, float[] color) {}

    private static final int CHUNKS_PER_TICK = 4;
    private static final Map<ChunkPos, List<OreEntry>> CHUNK_CACHE = new HashMap<>();
    private static final Queue<ChunkPos> SCAN_QUEUE = new ArrayDeque<>();
    private static ChunkPos lastAnchorChunk = null;
    private static int rescanCooldown = 0;

    private OreScanner() {}

    public static void clear() {
        CHUNK_CACHE.clear();
        SCAN_QUEUE.clear();
        lastAnchorChunk = null;
        rescanCooldown = 0;
    }

    public static void forceRescan() {
        clear();
    }

    public static void onClientTick(Minecraft mc) {
        if (!EspConfig.oreEspEnabled || mc.level == null || mc.player == null) {
            return;
        }

        ClientLevel level = mc.level;
        ChunkPos currentChunk = FreeCamController.getAnchorChunk(mc.player.blockPosition());
        int radius = EspConfig.oreChunkRadius;

        if (!currentChunk.equals(lastAnchorChunk) || ++rescanCooldown >= 100) {
            lastAnchorChunk = currentChunk;
            rescanCooldown = 0;
            pruneDistantChunks(currentChunk, radius + 1);
            enqueueNearbyChunks(currentChunk, radius);
        }

        for (int i = 0; i < CHUNKS_PER_TICK && !SCAN_QUEUE.isEmpty(); i++) {
            ChunkPos target = SCAN_QUEUE.poll();
            if (target != null) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(target.x, target.z);
                if (chunk != null) {
                    CHUNK_CACHE.put(target, scanChunk(chunk));
                }
            }
        }
    }

    public static Map<ChunkPos, List<OreEntry>> getCachedOres() {
        return Collections.unmodifiableMap(CHUNK_CACHE);
    }

    private static void pruneDistantChunks(ChunkPos center, int maxRadius) {
        Iterator<ChunkPos> it = CHUNK_CACHE.keySet().iterator();
        while (it.hasNext()) {
            ChunkPos pos = it.next();
            if (Math.abs(pos.x - center.x) > maxRadius || Math.abs(pos.z - center.z) > maxRadius) {
                it.remove();
            }
        }
    }

    private static void enqueueNearbyChunks(ChunkPos center, int radius) {
        SCAN_QUEUE.clear();
        List<ChunkPos> nearby = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                nearby.add(new ChunkPos(center.x + dx, center.z + dz));
            }
        }
        nearby.sort(Comparator.comparingInt(c -> {
            int dx = c.x - center.x;
            int dz = c.z - center.z;
            return dx * dx + dz * dz;
        }));
        SCAN_QUEUE.addAll(nearby);
    }

    private static List<OreEntry> scanChunk(LevelChunk chunk) {
        List<OreEntry> found = new ArrayList<>();
        LevelChunkSection[] sections = chunk.getSections();
        int minSectionY = chunk.getMinSectionY();
        int baseX = chunk.getPos().getMinBlockX();
        int baseZ = chunk.getPos().getMinBlockZ();

        for (int s = 0; s < sections.length; s++) {
            LevelChunkSection section = sections[s];
            if (section == null || section.hasOnlyAir()) {
                continue;
            }

            int sectionBaseY = (minSectionY + s) << 4;
            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        BlockState state = section.getBlockState(x, y, z);
                        float[] color = matchOreColor(state.getBlock());
                        if (color != null) {
                            found.add(new OreEntry(new BlockPos(baseX + x, sectionBaseY + y, baseZ + z), color));
                        }
                    }
                }
            }
        }
        return found;
    }

    private static float[] matchOreColor(Block block) {
        if (EspConfig.oreDiamond && (block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE)) {
            return EspConfig.COLOR_DIAMOND;
        }
        if (EspConfig.oreDebris && block == Blocks.ANCIENT_DEBRIS) {
            return EspConfig.COLOR_DEBRIS;
        }
        if (EspConfig.oreEmerald && (block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE)) {
            return EspConfig.COLOR_EMERALD;
        }
        if (EspConfig.oreGold && (block == Blocks.GOLD_ORE || block == Blocks.DEEPSLATE_GOLD_ORE || block == Blocks.NETHER_GOLD_ORE)) {
            return EspConfig.COLOR_GOLD;
        }
        return null;
    }
}
