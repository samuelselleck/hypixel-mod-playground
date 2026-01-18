# Hytale Mod Development

## Project Structure

- `src/main/java/com/example/mymod/MyMod.java` - Plugin entry point
- `src/main/resources/manifest.json` - Plugin metadata
- `build.gradle` - Build configuration

## Workflow

**User responsibilities:**
- Run server: `./run.sh` (from hytale_modding directory)
- Reload mod: `/plugin reload MyMod:MyMod` (in server console)
- Stop server: Ctrl+C

**Claude responsibilities:**
- Edit code
- Build: `./gradlew clean build` (from mymod directory)

## Important Notes

- Always use `clean build` to avoid JAR corruption
- Wait for build to complete before reloading
- If you get "ZipFile invalid LOC header" errors, rebuild and reload again

## Server Connection

`localhost:5520` (UDP/QUIC)

## First Run Authentication

```
/auth login device
/auth persistence Encrypted
```

## Command Example

```java
import com.hypixel.hytale.server.core.command.system.basecommands.CommandBase;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.protocol.GameMode;

public static class MyCommand extends CommandBase {
    public MyCommand() {
        super("commandname", "Description");
        setPermissionGroup(GameMode.Adventure);
    }

    @Override
    protected void executeSync(CommandContext ctx) {
        ctx.sendMessage(Message.raw("Hello!"));
    }
}

// Register in setup():
getCommandRegistry().registerCommand(new MyCommand());
```

## Exploring the API

Find classes:
```bash
jar tf "$HOME/Library/Application Support/Hytale/install/release/package/game/latest/Server/HytaleServer.jar" | grep "keyword"
```

Inspect a class:
```bash
unzip -q -o "$HOME/Library/Application Support/Hytale/install/release/package/game/latest/Server/HytaleServer.jar" -d /tmp/hytale_jar path/to/Class.class
javap -p /tmp/hytale_jar/path/to/Class.class
```
