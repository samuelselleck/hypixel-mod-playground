package com.example.mymod;

/*
 * =============================================================================
 * HYTALE PLUGIN API - AVAILABLE HOOKS & FEATURES
 * =============================================================================
 *
 * REGISTRIES (from JavaPlugin/PluginBase):
 * - getCommandRegistry()      → Register custom commands
 * - getEventRegistry()        → Subscribe to game events
 * - getAssetRegistry()        → Register custom assets (blocks, items, models, sounds)
 * - getEntityRegistry()       → Register custom entity types
 * - getBlockStateRegistry()   → Register custom block states/metadata
 * - getTaskRegistry()         → Schedule async tasks
 * - getEntityStoreRegistry()  → Register entity data stores (ECS components)
 * - getChunkStoreRegistry()   → Register chunk data stores
 * - getClientFeatureRegistry()→ Register client-side features
 *
 * EVENTS - Player:
 * - PlayerConnectEvent        → Player joins world (has Player reference)
 * - PlayerDisconnectEvent     → Player leaves (has disconnect reason)
 * - PlayerChatEvent           → Chat message (ASYNC, CANCELLABLE, can modify content)
 * - PlayerReadyEvent          → Player fully loaded
 * - PlayerInteractEvent       → Player interacts with something
 * - PlayerCraftEvent          → Player crafts an item
 * - PlayerMouseButtonEvent    → Mouse click input
 * - PlayerMouseMotionEvent    → Mouse movement input
 *
 * EVENTS - Blocks/Items:
 * - PlaceBlockEvent           → Block placed (CANCELLABLE, has item, position, rotation)
 * - BreakBlockEvent           → Block broken (CANCELLABLE, has item, position, blockType)
 * - DamageBlockEvent          → Block damaged (CANCELLABLE)
 * - UseBlockEvent             → Block used/interacted (CANCELLABLE)
 * - DropItemEvent             → Item dropped (CANCELLABLE)
 * - CraftRecipeEvent          → Recipe crafted (CANCELLABLE)
 *
 * EVENTS - World:
 * - StartWorldEvent           → World starts
 * - AddWorldEvent             → World added to universe
 * - RemoveWorldEvent          → World removed
 * - AllWorldsLoadedEvent      → All worlds finished loading
 * - ChunkSaveEvent            → Chunk saved
 * - ChunkUnloadEvent          → Chunk unloaded
 * - MoonPhaseChangeEvent      → Moon phase changed
 *
 * EVENTS - Entity:
 * - EntityEvent               → Base entity event
 * - EntityRemoveEvent         → Entity removed from world
 * - LivingEntityInventoryChangeEvent → Inventory changed
 *
 * EVENTS - Server:
 * - BootEvent                 → Server boot
 * - ShutdownEvent             → Server shutdown
 * - PluginEvent               → Plugin lifecycle events
 *
 * EVENTS - Permissions:
 * - PlayerPermissionChangeEvent → Permission changed
 * - PlayerGroupEvent          → Player added/removed from group
 *
 * ENTITY COMPONENTS (ECS - attach to entities):
 * - TransformComponent        → Position, rotation
 * - ModelComponent            → 3D model
 * - AudioComponent            → Sounds
 * - UUIDComponent             → Unique ID
 * - DisplayNameComponent      → Display name
 * - BoundingBox               → Collision bounds
 * - Invulnerable              → Cannot be damaged
 * - Intangible                → No collision
 * - ItemComponent             → Item data
 * - DamageDataComponent       → Damage tracking
 * - EffectControllerComponent → Visual effects
 *
 * ASSET TYPES (custom content):
 * - BlockType                 → Custom blocks (textures, models, properties)
 * - Item                      → Custom items (tools, weapons, armor, consumables)
 * - CraftingRecipe            → Custom recipes
 * - SoundEvent                → Custom sounds
 * - Particle                  → Custom particles
 * - Model                     → Custom 3D models
 * - Environment               → Custom environments
 *
 * COMMANDS:
 * - Extend CommandBase for simple commands
 * - Use CommandContext to send messages, get player info
 * - Set permission level with setPermissionGroup(GameMode.X)
 *
 * =============================================================================
 */

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.protocol.GameMode;

// Event imports
import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;

import javax.annotation.Nonnull;

public class MyMod extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public MyMod(@Nonnull JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Loading " + getName() + " v" + getManifest().getVersion());
    }

    @Override
    protected void setup() {
        LOGGER.atInfo().log("Setting up " + getName());

        // Register commands
        getCommandRegistry().registerCommand(new MyModCommand());

        // Register event listeners
        setupEventListeners();
    }

    private void setupEventListeners() {
        // Example 1: Player Connect Event - welcome message
        getEventRegistry().registerGlobal(PlayerConnectEvent.class, event -> {
            String playerName = event.getPlayerRef().getUsername();
            LOGGER.atInfo().log("Player connected: " + playerName);

            // Send welcome message to the player
            event.getPlayer().sendMessage(Message.raw("Welcome to the server, " + playerName + "!"));
            event.getPlayer().sendMessage(Message.raw("This server is running MyMod. Type /mymod for info."));
        });
    }

    @Override
    protected void start() {
        LOGGER.atInfo().log(getName() + " started!");
    }

    @Override
    protected void shutdown() {
        LOGGER.atInfo().log(getName() + " shutting down");
    }

    // === COMMANDS ===

    public static class MyModCommand extends CommandBase {
        public MyModCommand() {
            super("mymod", "Shows MyMod info and available commands");
            setPermissionGroup(GameMode.Adventure);
        }

        @Override
        protected void executeSync(CommandContext ctx) {
            ctx.sendMessage(Message.raw("=== MyMod Examples ==="));
            ctx.sendMessage(Message.raw("This mod demonstrates Hytale modding features:"));
            ctx.sendMessage(Message.raw("- Event Listeners (welcome message on join)"));
            ctx.sendMessage(Message.raw("- Custom Commands (/mymod)"));
        }
    }
}
