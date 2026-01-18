#!/bin/bash
cd "$(dirname "$0")"

# Build all mods
for mod in */build.gradle; do
    dir=$(dirname "$mod")
    echo "Building $dir..."
    (cd "$dir" && ./gradlew build) || exit 1
done

# Collect all mod paths (absolute paths)
MOD_PATHS=""
for dir in */build/libs; do
    if [ -d "$dir" ]; then
        ABS_PATH="$(cd "$dir" && pwd)"
        if [ -z "$MOD_PATHS" ]; then
            MOD_PATHS="$ABS_PATH"
        else
            MOD_PATHS="$MOD_PATHS,$ABS_PATH"
        fi
    fi
done

echo "Loading mods from: $MOD_PATHS"

# Run server
java -jar "$HOME/Library/Application Support/Hytale/install/release/package/game/latest/Server/HytaleServer.jar" \
    --allow-op \
    --disable-sentry \
    --assets="$HOME/Library/Application Support/Hytale/install/release/package/game/latest/Assets.zip" \
    --mods="$MOD_PATHS"
