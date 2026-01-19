# Hytale Server Modding Setup (Mac)

> **WARNING: This is a vibecoded project.**
> Built rapidly with AI assistance. Expect rough edges, incomplete features, and code that works but isn't pretty. Use at your own risk.

## Directory Structure

```
hytale_modding/
├── Assets.zip          # Game assets (3.3GB) - needed for server
├── Server/             # Hytale server files
│   ├── HytaleServer.jar
│   ├── HytaleServer.aot   # AOT cache for faster startup
│   └── mods/              # Deploy plugins here
├── redstone/           # Redstone mod - wires, NOT gates, input blocks
└── mymod/              # Template plugin project
```

## Mods

### Redstone Mod (`redstone/`)

A functional redstone system with:

- **Redstone Wire** - Connects components, propagates power
- **Input Block** - Toggle switch (right-click to turn on/off)
- **NOT Gate** - Inverts signal (outputs ON when input is OFF)

Features:
- Directional NOT gates with 6-way placement (DoublePipe rotation)
- Network-based power propagation with proper isolation
- Custom 3D models and textures

```bash
cd redstone
./gradlew deploy    # Build and deploy to Server/mods/
```

## Quick Start

```bash
# Build all mods and run server
./run.sh
```

This script builds all mods and starts the server using the Hytale installation at:
```
~/Library/Application Support/Hytale/install/release/package/game/latest/
```

**Requirement:** You need Hytale installed via the official launcher.

### Individual Mod Commands

```bash
# From any mod directory (redstone/, mymod/, etc.)

# Build plugin
./gradlew build

# Build and deploy to Server/mods/
./gradlew deploy

# Run dev server with your plugin
./gradlew runServer
```

## Running the Server Manually

```bash
cd Server
java -XX:AOTCache=HytaleServer.aot -jar HytaleServer.jar --assets ../Assets.zip
```

First run requires authentication:
```
/auth login device
```
Follow the URL and enter the code. Then for persistence:
```
/auth persistence Encrypted
```

## Server Configuration

| Flag | Description |
|------|-------------|
| `--assets <path>` | Path to Assets.zip |
| `--bind <port>` | Change port (default: 5520 UDP) |
| `--allow-op` | Allow operator commands |
| `--disable-sentry` | Disable crash reporting (use during dev) |
| `--mods <paths>` | Comma-separated mod directories/files |
| `--accept-early-plugins` | Load early/experimental plugins |

## Plugin Development

See `mymod/` for a basic template, or `redstone/` for a complete example with custom blocks, interactions, and tick procedures.

### Project Structure

```
mymod/
├── build.gradle           # Build config
├── gradle.properties      # Version, Java version, settings
├── settings.gradle        # Project name
├── gradlew                # Build script (no gradle install needed)
└── src/main/
    ├── java/com/example/mymod/MyMod.java
    └── resources/manifest.json
```

### manifest.json Format

```json
{
    "Group": "MyMod",
    "Name": "MyMod",
    "Version": "1.0.0",
    "Description": "Plugin description",
    "Authors": [{"Name": "Your Name"}],
    "Main": "com.example.mymod.MyMod",
    "ServerVersion": "*",
    "Dependencies": {},
    "IncludesAssetPack": false
}
```

### Plugin Lifecycle

```java
public class MyMod extends JavaPlugin {
    public MyMod(JavaPluginInit init) {
        super(init);
        // Called when plugin is loaded
    }

    @Override
    protected void setup() {
        // Register commands, events, assets
    }

    @Override
    protected void start() {
        // Called after all plugins are set up
    }

    @Override
    protected void shutdown() {
        // Cleanup on server stop
    }
}
```

### Key APIs

| Registry | Purpose |
|----------|---------|
| `getCommandRegistry()` | Register commands |
| `getEventRegistry()` | Subscribe to events |
| `getAssetRegistry()` | Register custom assets |
| `getEntityRegistry()` | Register entity types |
| `getBlockStateRegistry()` | Register block states |
| `getTaskRegistry()` | Schedule async tasks |
| `getLogger()` | Logging (use instead of System.out) |

### Registering a Command

```java
@Override
protected void setup() {
    getCommandRegistry().registerCommand(new MyCommand());
}

public class MyCommand extends CommandBase {
    public MyCommand() {
        super("mycommand", "Description here");
        setPermissionGroup(GameMode.Adventure); // Anyone can use
    }

    @Override
    protected void executeSync(CommandContext ctx) {
        ctx.sendMessage(Message.raw("Hello!"));
    }
}
```

## Technical Details

### Requirements
- Java 25 (Adoptium Temurin recommended)
- 4GB+ RAM for server
- UDP port 5520 (QUIC protocol, not TCP)

### Architecture
- **ECS (Entity Component System)** - Custom implementation
- **30 TPS** server tick rate (vs Minecraft's 20)
- **32x32 chunk size** (vs Minecraft's 16x16)
- **QUIC protocol** over UDP
- **NoesisGUI/XAML** for custom UIs

### Key Differences from Minecraft
1. Server-side only modding (no client mods)
2. Assets auto-download to clients on connect
3. Native plugin system (no Bukkit/Spigot needed)
4. Built-in server transfer packets (no BungeeCord needed)
5. Java 25 required

### Performance Tips
- Use ZGC garbage collector for lower latency
- Pre-generate worlds to avoid worldgen CPU spikes
- Limit view distance to 12 chunks (384 blocks) for RAM savings
- Gaming CPUs (high single-core) > server CPUs

## Useful Resources

- [Hytale Modding Docs](https://britakee-studios.gitbook.io/hytale-modding-documentation/)
- [Plugin Template](https://github.com/Build-9/Hytale-Example-Project)
- [CurseForge Plugin Guide](https://support.curseforge.com/en/support/solutions/articles/9000273186)
- [Server Manual](https://support.hytale.com/hc/en-us/articles/45326769420827)
- [Nitrado WebServer Plugin](https://github.com/nitrado/hytale-plugin-webserver) - Example plugin

## Helix LSP Setup

For Java LSP support in Helix, install jdtls:
```bash
brew install jdtls
```

Add to `~/.config/helix/languages.toml`:
```toml
[[language]]
name = "java"
language-servers = ["jdtls"]
```

Generate Eclipse project files for jdtls:
```bash
./gradlew eclipse
```
