package com.example.redstone;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.protocol.GameMode;

import javax.annotation.Nonnull;

public class RedstoneMod extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public RedstoneMod(@Nonnull JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Loading " + getName() + " v" + getManifest().getVersion());
    }

    @Override
    protected void setup() {
        LOGGER.atInfo().log("Setting up " + getName());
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
