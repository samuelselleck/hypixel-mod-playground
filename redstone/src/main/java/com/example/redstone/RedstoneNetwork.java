package com.example.redstone;

import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;

import java.util.*;

/**
 * Utility class for recalculating redstone network states.
 * Call recalculate() whenever a redstone component changes state or is placed/broken.
 */
public class RedstoneNetwork {

    private static final int[][] NEIGHBORS = {
        {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}
    };

    /**
     * Recalculate redstone network state starting from a position.
     * Finds all connected wires, checks for power sources, updates states,
     * and marks NOT gates whose inputs are affected.
     */
    public static void recalculate(World world, int x, int y, int z) {
        recalculateFrom(world, x, y, z, new HashSet<>());
    }

    /**
     * Recalculate after a block is broken at position (x, y, z).
     * Handles the case where breaking a wire might split a network into multiple parts.
     */
    public static void recalculateAfterBreak(World world, int x, int y, int z) {
        Set<Long> alreadyProcessed = new HashSet<>();

        // Only recalculate from neighboring WIRES, not from NOT gates or other blocks
        // This prevents incorrectly propagating through NOT gates' non-input/output sides
        for (int[] d : NEIGHBORS) {
            int nx = x + d[0], ny = y + d[1], nz = z + d[2];

            if (ny < 0 || ny >= 320) continue;

            WorldChunk chunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(nx, nz));
            if (chunk == null) continue;

            BlockType block = chunk.getBlockType(nx & 31, ny, nz & 31);
            if (block == null) continue;

            // Only start recalculation from wire blocks
            if (!block.getId().contains("Wire")) continue;

            long nkey = posKey(nx, ny, nz);

            // Skip if already processed as part of another network
            if (alreadyProcessed.contains(nkey)) continue;

            // Recalculate from this wire, collecting all processed positions
            recalculateFrom(world, nx, ny, nz, alreadyProcessed);
        }
    }

    /**
     * Core recalculation logic. Starts from a single position (not neighbors).
     * Adds all processed wire positions to alreadyProcessed set.
     */
    private static void recalculateFrom(World world, int startX, int startY, int startZ, Set<Long> alreadyProcessed) {
        Set<Long> wireNetwork = new HashSet<>();
        Set<Long> notGatesToTick = new HashSet<>();
        Set<Long> visited = new HashSet<>();
        Queue<int[]> queue = new LinkedList<>();

        // Check if starting position is a wire
        if (startY >= 0 && startY < 320) {
            WorldChunk startChunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(startX, startZ));
            if (startChunk != null) {
                BlockType startBlock = startChunk.getBlockType(startX & 31, startY, startZ & 31);
                if (startBlock != null && startBlock.getId().contains("Wire")) {
                    queue.add(new int[]{startX, startY, startZ});
                } else {
                    // Starting position is not a wire - process each neighboring wire as a SEPARATE network
                    // (same approach as recalculateAfterBreak)
                    for (int[] d : NEIGHBORS) {
                        int nx = startX + d[0], ny = startY + d[1], nz = startZ + d[2];
                        if (ny < 0 || ny >= 320) continue;

                        long nkey = posKey(nx, ny, nz);
                        if (alreadyProcessed.contains(nkey)) continue;

                        WorldChunk nchunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(nx, nz));
                        if (nchunk == null) continue;
                        BlockType nblock = nchunk.getBlockType(nx & 31, ny, nz & 31);
                        if (nblock == null) continue;

                        if (nblock.getId().contains("Wire")) {
                            recalculateFrom(world, nx, ny, nz, alreadyProcessed);
                        }
                    }

                    // Enable ticking for NOT gates so they compute their initial state
                    if (startBlock != null && startBlock.getId().contains("Not")) {
                        startChunk.setTicking(startX & 31, startY, startZ & 31, true);
                    }
                    return; // Already handled via recursive calls
                }
            }
        }

        // Flood fill to find all wires and collect NOT gates whose inputs we touch
        while (!queue.isEmpty()) {
            int[] pos = queue.poll();
            int px = pos[0], py = pos[1], pz = pos[2];

            long key = posKey(px, py, pz);
            if (visited.contains(key)) continue;
            visited.add(key);

            if (py < 0 || py >= 320) continue;

            WorldChunk chunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(px, pz));
            if (chunk == null) continue;

            BlockType block = chunk.getBlockType(px & 31, py, pz & 31);
            if (block == null) continue;

            String id = block.getId();

            if (id.contains("Wire")) {
                wireNetwork.add(key);

                // Check all neighbors
                for (int[] d : NEIGHBORS) {
                    int nx = px + d[0], ny = py + d[1], nz = pz + d[2];
                    long nkey = posKey(nx, ny, nz);

                    if (visited.contains(nkey)) continue;

                    // Check what the neighbor is before adding to queue
                    if (ny < 0 || ny >= 320) continue;
                    WorldChunk nchunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(nx, nz));
                    if (nchunk == null) continue;
                    BlockType nblock = nchunk.getBlockType(nx & 31, ny, nz & 31);
                    if (nblock == null) continue;

                    String nid = nblock.getId();

                    if (nid.contains("Wire")) {
                        // Continue flood fill through wires
                        queue.add(new int[]{nx, ny, nz});
                    } else if (nid.contains("Not")) {
                        // Check if this wire is on the NOT gate's INPUT side
                        int[] inDir = RedstoneDirections.getNotInputDir(nchunk, nx, ny, nz);
                        int inputX = nx + inDir[0], inputY = ny + inDir[1], inputZ = nz + inDir[2];

                        // If wire position matches the NOT gate's input side
                        if (px == inputX && py == inputY && pz == inputZ) {
                            notGatesToTick.add(nkey);
                        }
                        // Don't continue through NOT gates
                    }
                    // Input blocks are checked separately as power sources
                }
            }
        }

        // Track all wires we found so caller can skip them
        alreadyProcessed.addAll(wireNetwork);

        if (wireNetwork.isEmpty()) {
            return;
        }

        // Step 2: Check if any power source is powering this network
        boolean hasPower = false;
        for (Long wireKey : wireNetwork) {
            if (hasAdjacentPowerSource(world, wireKey)) {
                hasPower = true;
                break;
            }
        }

        // Step 3: Update all wires in the network
        String targetState = hasPower ? "on" : "default";
        for (Long wireKey : wireNetwork) {
            int[] pos = fromPosKey(wireKey);
            updateWireState(world, pos[0], pos[1], pos[2], targetState);
        }

        // Step 4: Mark NOT gates whose inputs we found during flood fill
        for (Long notKey : notGatesToTick) {
            int[] pos = fromPosKey(notKey);
            WorldChunk chunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(pos[0], pos[2]));
            if (chunk != null) {
                chunk.setTicking(pos[0] & 31, pos[1], pos[2] & 31, true);
            }
        }
    }

    /**
     * Check if a wire position has any adjacent power source that is ON.
     * Power sources: Input blocks (any side), NOT gates (output side only)
     */
    private static boolean hasAdjacentPowerSource(World world, long wireKey) {
        int[] wirePos = fromPosKey(wireKey);
        int wx = wirePos[0], wy = wirePos[1], wz = wirePos[2];

        for (int[] d : NEIGHBORS) {
            int nx = wx + d[0], ny = wy + d[1], nz = wz + d[2];

            if (ny < 0 || ny >= 320) continue;

            WorldChunk chunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(nx, nz));
            if (chunk == null) continue;

            BlockType block = chunk.getBlockType(nx & 31, ny, nz & 31);
            if (block == null) continue;

            String id = block.getId();
            String state = getState(block);

            // Input blocks power all adjacent when ON
            if (id.contains("Input") && "on".equals(state)) {
                return true;
            }

            // NOT gates only power from their output side
            if (id.contains("Not") && "on".equals(state)) {
                int[] outDir = RedstoneDirections.getNotOutputDir(chunk, nx, ny, nz);
                // Check if wire is on the output side of this NOT gate
                int outX = nx + outDir[0], outY = ny + outDir[1], outZ = nz + outDir[2];
                if (outX == wx && outY == wy && outZ == wz) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void updateWireState(World world, int x, int y, int z, String targetState) {
        WorldChunk chunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(x, z));
        if (chunk == null) return;

        BlockType block = chunk.getBlockType(x & 31, y, z & 31);
        if (block == null || !block.getId().contains("Wire")) return;

        String currentState = getState(block);
        if (targetState.equals(currentState)) return;

        String key = block.getBlockKeyForState(targetState);
        if (key == null) return;
        int newId = BlockType.getAssetMap().getIndex(key);
        if (newId == Integer.MIN_VALUE) return;
        BlockType newType = BlockType.getAssetMap().getAsset(newId);
        int rot = chunk.getRotationIndex(x & 31, y, z & 31);
        chunk.setBlock(x & 31, y, z & 31, newId, newType, rot, 0, 260);
    }

    private static String getState(BlockType block) {
        String s = block.getStateForBlock(block);
        return s != null ? s : "default";
    }

    private static long posKey(int x, int y, int z) {
        return ((long)x & 0x3FFFFFF) | (((long)z & 0x3FFFFFF) << 26) | (((long)y & 0xFFF) << 52);
    }

    private static int[] fromPosKey(long key) {
        int x = (int)(key & 0x3FFFFFF);
        if (x >= 0x2000000) x -= 0x4000000; // Sign extend
        int z = (int)((key >> 26) & 0x3FFFFFF);
        if (z >= 0x2000000) z -= 0x4000000; // Sign extend
        int y = (int)((key >> 52) & 0xFFF);
        return new int[]{x, y, z};
    }
}
