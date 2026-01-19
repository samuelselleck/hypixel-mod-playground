package com.example.redstone.interaction;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.codecs.map.MapCodec;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.example.redstone.RedstoneNetwork;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class RedstoneToggleInteraction extends SimpleBlockInteraction {

    public static final BuilderCodec<RedstoneToggleInteraction> CODEC =
        BuilderCodec.builder(RedstoneToggleInteraction.class, RedstoneToggleInteraction::new, SimpleBlockInteraction.CODEC)
            .appendInherited(new KeyedCodec<>("Changes", new MapCodec<>(Codec.STRING, HashMap::new)),
                (o, v) -> o.stateChanges = v, o -> o.stateChanges, (o, p) -> o.stateChanges = p.stateChanges)
            .add()
            .build();

    protected Map<String, String> stateChanges;

    @Override
    protected void interactWithBlock(
            @Nonnull World world,
            @Nonnull CommandBuffer<EntityStore> commandBuffer,
            @Nonnull InteractionType type,
            @Nonnull InteractionContext context,
            @Nullable ItemStack itemInHand,
            @Nonnull Vector3i targetBlock,
            @Nonnull CooldownHandler cooldownHandler) {

        int x = targetBlock.getX(), y = targetBlock.getY(), z = targetBlock.getZ();
        WorldChunk chunk = world.getChunkIfInMemory(ChunkUtil.indexChunkFromBlock(x, z));
        if (chunk == null) return;

        BlockType current = chunk.getBlockType(x & 31, y, z & 31);
        if (current == null) return;

        String currentState = getState(current);
        String newState = stateChanges.get(currentState);
        if (newState == null) return;

        // Toggle the input block
        setBlockState(world, chunk, x, y, z, current, newState);

        // Recalculate the connected network
        RedstoneNetwork.recalculate(world, x, y, z);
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

    @Override
    protected void simulateInteractWithBlock(
            @Nonnull InteractionType type,
            @Nonnull InteractionContext context,
            @Nullable ItemStack itemInHand,
            @Nonnull World world,
            @Nonnull Vector3i targetBlock) {
        // Client-side simulation - no-op for now
    }

    @Override
    @Nonnull
    protected com.hypixel.hytale.protocol.Interaction generatePacket() {
        return new com.hypixel.hytale.protocol.ChangeStateInteraction();
    }

    @Override
    protected void configurePacket(com.hypixel.hytale.protocol.Interaction packet) {
        super.configurePacket(packet);
        ((com.hypixel.hytale.protocol.ChangeStateInteraction) packet).stateChanges = this.stateChanges;
    }
}
