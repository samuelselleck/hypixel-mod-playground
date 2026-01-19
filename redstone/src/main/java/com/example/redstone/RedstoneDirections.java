package com.example.redstone;

import com.hypixel.hytale.server.core.asset.type.blocktype.config.Rotation;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.RotationTuple;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;

/**
 * Centralized direction logic for redstone components.
 *
 * For DoublePipe VariantRotation with BlockNormal placement:
 * - pitch=0 (None): Default vertical, output points UP
 * - pitch=90 (Ninety): Horizontal, output determined by yaw
 * - pitch=180 (OneEighty): Vertical, output points DOWN
 *
 * Texture mapping (for vertical default):
 * - Up texture = Output face
 * - Down texture = Input face
 * - North texture = Top (when horizontal)
 * - South texture = Bottom (when horizontal)
 * - East/West textures = Sides
 */
public class RedstoneDirections {

    // Direction offsets: [dx, dy, dz]
    private static final int[] DIR_UP = {0, 1, 0};
    private static final int[] DIR_DOWN = {0, -1, 0};
    private static final int[] DIR_NORTH = {0, 0, -1};
    private static final int[] DIR_SOUTH = {0, 0, 1};
    private static final int[] DIR_EAST = {1, 0, 0};
    private static final int[] DIR_WEST = {-1, 0, 0};

    /**
     * Result containing input and output directions for a NOT gate.
     */
    public static class NotGateDirections {
        public final int[] inputDir;
        public final int[] outputDir;

        public NotGateDirections(int[] inputDir, int[] outputDir) {
            this.inputDir = inputDir;
            this.outputDir = outputDir;
        }
    }

    /**
     * Get input/output directions for a NOT gate based on its rotation.
     *
     * @param chunk The world chunk containing the block
     * @param x Block x coordinate
     * @param y Block y coordinate
     * @param z Block z coordinate
     * @return NotGateDirections containing input and output direction offsets
     */
    public static NotGateDirections getNotGateDirections(WorldChunk chunk, int x, int y, int z) {
        int rotIndex = chunk.getRotationIndex(x & 31, y, z & 31);
        RotationTuple rotation = RotationTuple.get(rotIndex);
        return getNotGateDirections(rotation);
    }

    /**
     * Get input/output directions for a NOT gate based on rotation tuple.
     */
    public static NotGateDirections getNotGateDirections(RotationTuple rotation) {
        Rotation pitch = rotation.pitch();
        Rotation yaw = rotation.yaw();

        if (pitch == Rotation.None) {
            // Default vertical: output UP, input from DOWN
            return new NotGateDirections(DIR_DOWN, DIR_UP);
        } else if (pitch == Rotation.OneEighty) {
            // Flipped vertical: output DOWN, input from UP
            return new NotGateDirections(DIR_UP, DIR_DOWN);
        } else {
            // Horizontal (pitch=90 or 270): use yaw to determine direction
            return getHorizontalDirections(yaw);
        }
    }

    /**
     * Get horizontal directions based on yaw rotation.
     * After pitch=90 rotation from vertical default:
     * - Original Up (output) -> South (for yaw=0)
     * - Original Down (input) -> North (for yaw=0)
     */
    private static NotGateDirections getHorizontalDirections(Rotation yaw) {
        switch (yaw) {
            case None:       // yaw=0: output South, input North
                return new NotGateDirections(DIR_NORTH, DIR_SOUTH);
            case Ninety:     // yaw=90: output East, input West
                return new NotGateDirections(DIR_WEST, DIR_EAST);
            case OneEighty:  // yaw=180: output North, input South
                return new NotGateDirections(DIR_SOUTH, DIR_NORTH);
            case TwoSeventy: // yaw=270: output West, input East
                return new NotGateDirections(DIR_EAST, DIR_WEST);
            default:
                return new NotGateDirections(DIR_NORTH, DIR_SOUTH);
        }
    }

    /**
     * Get the input direction for a NOT gate.
     */
    public static int[] getNotInputDir(WorldChunk chunk, int x, int y, int z) {
        return getNotGateDirections(chunk, x, y, z).inputDir;
    }

    /**
     * Get the output direction for a NOT gate.
     */
    public static int[] getNotOutputDir(WorldChunk chunk, int x, int y, int z) {
        return getNotGateDirections(chunk, x, y, z).outputDir;
    }
}
