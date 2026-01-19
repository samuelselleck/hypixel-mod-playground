package com.example.redstone.event;

import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.event.events.ecs.PlaceBlockEvent;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.example.redstone.RedstoneNetwork;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Listens for redstone block placement/breaking and triggers network recalculation.
 */
public class RedstoneBlockEventSystem {

    /**
     * Handles block placement events for redstone components.
     */
    public static class PlaceSystem extends EntityEventSystem<EntityStore, PlaceBlockEvent> {

        public PlaceSystem() {
            super(PlaceBlockEvent.class);
        }

        @Override
        public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
                           @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer,
                           @Nonnull PlaceBlockEvent event) {

            // Check if the item being placed is a redstone component
            if (event.getItemInHand() == null) return;
            String itemId = event.getItemInHand().getItemId();
            if (!isRedstoneBlock(itemId)) return;

            World world = store.getExternalData().getWorld();
            Vector3i pos = event.getTargetBlock();
            int x = pos.getX(), y = pos.getY(), z = pos.getZ();

            // Defer recalculate until after block is placed
            world.execute(() -> RedstoneNetwork.recalculate(world, x, y, z));
        }

        @Override
        @Nullable
        public Query<EntityStore> getQuery() {
            return Archetype.empty();
        }
    }

    /**
     * Handles block break events for redstone components.
     */
    public static class BreakSystem extends EntityEventSystem<EntityStore, BreakBlockEvent> {

        public BreakSystem() {
            super(BreakBlockEvent.class);
        }

        @Override
        public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
                           @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer,
                           @Nonnull BreakBlockEvent event) {

            // Check if the broken block is a redstone component
            BlockType blockType = event.getBlockType();
            if (blockType == null || !isRedstoneBlock(blockType.getId())) return;

            World world = store.getExternalData().getWorld();
            Vector3i pos = event.getTargetBlock();
            int x = pos.getX(), y = pos.getY(), z = pos.getZ();

            // Defer recalculate until after block is removed
            // Use recalculateAfterBreak to handle potential network splits
            world.execute(() -> RedstoneNetwork.recalculateAfterBreak(world, x, y, z));
        }

        @Override
        @Nullable
        public Query<EntityStore> getQuery() {
            return Archetype.empty();
        }
    }

    private static boolean isRedstoneBlock(String blockId) {
        return blockId != null && (
            blockId.contains("Wire") ||
            blockId.contains("Input") ||
            blockId.contains("Not")
        );
    }
}
