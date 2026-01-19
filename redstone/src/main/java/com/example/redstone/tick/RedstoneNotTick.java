package com.example.redstone.tick;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.asset.type.blocktick.BlockTickStrategy;
import com.hypixel.hytale.server.core.asset.type.blocktick.config.TickProcedure;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.example.redstone.RedstoneDirections;
import com.example.redstone.RedstoneDirections.NotGateDirections;
import com.example.redstone.RedstoneNetwork;

import javax.annotation.Nonnull;

public class RedstoneNotTick extends TickProcedure {

    public static final BuilderCodec<RedstoneNotTick> CODEC =
        BuilderCodec.builder(RedstoneNotTick.class, RedstoneNotTick::new, BASE_CODEC).build();

    @Override
    @Nonnull
    public BlockTickStrategy onTick(@Nonnull World world, WorldChunk chunk,
                                    int x, int y, int z, int blockId) {
        BlockType current = BlockType.getAssetMap().getAsset(blockId);
        if (current == null) return BlockTickStrategy.IGNORED;

        NotGateDirections dirs = RedstoneDirections.getNotGateDirections(chunk, x, y, z);
        int[] inDir = dirs.inputDir;
        int[] outDir = dirs.outputDir;

        // Check input side
        int inX = x + inDir[0], inY = y + inDir[1], inZ = z + inDir[2];
        boolean inputPowered = isBlockPowered(world, inX, inY, inZ);
        boolean shouldBeOn = !inputPowered; // NOT inverts

        String currentState = getState(current);
        String targetState = shouldBeOn ? "on" : "default";

        if (!targetState.equals(currentState)) {
            // State changed - update the NOT gate
            setBlockState(world, chunk, x, y, z, current, targetState);

            // Recalculate network from output side
            int outX = x + outDir[0], outY = y + outDir[1], outZ = z + outDir[2];
            RedstoneNetwork.recalculate(world, outX, outY, outZ);
        }

        return BlockTickStrategy.SLEEP;
    }

    private boolean isBlockPowered(World world, int x, int y, int z) {
        if (y < 0 || y >= 320) return false;
        WorldChunk chunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(x, z));
        if (chunk == null) return false;
        BlockType block = chunk.getBlockType(x & 31, y, z & 31);
        if (block == null) return false;
        return "on".equals(getState(block));
    }

    private String getState(BlockType block) {
        String s = block.getStateForBlock(block);
        return s != null ? s : "default";
    }

    private void setBlockState(World world, WorldChunk chunk, int x, int y, int z,
                               BlockType current, String newState) {
        String key = current.getBlockKeyForState(newState);
        if (key == null) return;
        int newId = BlockType.getAssetMap().getIndex(key);
        if (newId == Integer.MIN_VALUE) return;
        BlockType newType = BlockType.getAssetMap().getAsset(newId);
        int rot = chunk.getRotationIndex(x & 31, y, z & 31);
        chunk.setBlock(x & 31, y, z & 31, newId, newType, rot, 0, 260);
    }
}
