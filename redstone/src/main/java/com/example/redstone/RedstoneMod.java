package com.example.redstone;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.asset.type.blocktick.config.TickProcedure;
import com.hypixel.hytale.protocol.GameMode;
import com.example.redstone.interaction.RedstoneToggleInteraction;
import com.example.redstone.tick.RedstoneNotTick;
import com.example.redstone.event.RedstoneBlockEventSystem;

import javax.annotation.Nonnull;

public class RedstoneMod extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public RedstoneMod(@Nonnull JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Loading " + getName() + " v" + getManifest().getVersion());
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void setup() {
        LOGGER.atInfo().log("Setting up " + getName());

        // Register custom interaction for redstone toggle with propagation
        Interaction.CODEC.register("RedstoneToggle",
            RedstoneToggleInteraction.class,
            RedstoneToggleInteraction.CODEC);

        LOGGER.atInfo().log("Registered RedstoneToggle interaction");

        // Register tick procedure for NOT gates
        TickProcedure.CODEC.register("RedstoneNot",
            RedstoneNotTick.class,
            RedstoneNotTick.CODEC);
        LOGGER.atInfo().log("Registered RedstoneNot tick procedure");

        // Register block place/break event systems
        getEntityStoreRegistry().registerSystem(new RedstoneBlockEventSystem.PlaceSystem());
        getEntityStoreRegistry().registerSystem(new RedstoneBlockEventSystem.BreakSystem());
        LOGGER.atInfo().log("Registered redstone block event systems");

        getCommandRegistry().registerCommand(new RedstoneCommand());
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

    public static class RedstoneCommand extends CommandBase {
        public RedstoneCommand() {
            super("redstone", "Redstone mod commands");
            setPermissionGroup(GameMode.Adventure);
        }

        @Override
        protected void executeSync(CommandContext ctx) {
            ctx.sendMessage(Message.raw("Redstone enabled!"));
        }
    }
}
