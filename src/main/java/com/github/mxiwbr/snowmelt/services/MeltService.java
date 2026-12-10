package com.github.mxiwbr.snowmelt.services;

import com.github.mxiwbr.snowmelt.SnowMelt;
import com.github.mxiwbr.snowmelt.config.Config;
import com.github.mxiwbr.snowmelt.utils.ConsoleUtils;
import com.github.mxiwbr.snowmelt.utils.MeltUtils;
import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.type.Snow;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static com.github.mxiwbr.snowmelt.utils.ConsoleUtils.log;

/**
 * Runs the repeating melt task and contains all melting logic.
 * Every cycle:
 * 1. Skip the world if it is disabled, not a normal world, it is not in the daytime-limit window or it is raining (if not allowed).
 * 2. Collect all loaded chunks around online players.
 * 3. Per chunk, pick random columns (config: melting.samples-per-chunk, each rolled against melting.melt-chance).
 * 4. Per column: find the top block, check what it is, the sky light above it and the biome, then melt one step.
 */
public final class MeltService {

    /**
     * The kinds of blocks the plugin can melt
     */
    public enum FusibleBlock {
        SNOW_LAYER,
        SNOW_BLOCK,
        ICE
    }

    private static BukkitTask task;

    /**
     * Starts the repeating melt task (stops a running one first). Has to be called again after the interval changed in the config.
     */
    public static void start() {

        stop();

        final int interval = SnowMelt.CONFIG.getIntervalTicks();
        task = Bukkit.getScheduler().runTaskTimer(SnowMelt.INSTANCE, MeltService::runCycle, interval, interval);

        log("Melt task started (interval: " + interval + " ticks).", ConsoleUtils.LogType.ADDITIONAL_INFO);

    }

    /**
     * Stops the repeating melt task
     */
    public static void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public static void restart() {
        start();
    }

    /**
     * One melt cycle over all worlds. Runs on the main server thread.
     */
    private static void runCycle() {

        final Config config = SnowMelt.CONFIG;

        if (!config.isPluginEnabled()) {
            return;
        }

        int melted = 0;

        for (World world : Bukkit.getWorlds()) {

            if (isWorldEligible(world)) {
                melted += processWorld(world);
            }

        }

        if (melted > 0) {
            log("Melted " + melted + " block(s) in this cycle.", ConsoleUtils.LogType.ADDITIONAL_INFO);
        }

    }

    /**
     * Checks all world-wide conditions like world type, disabled worlds, time of day and weather
     */
    private static boolean isWorldEligible(World world) {

        final Config config = SnowMelt.CONFIG;

        if (world.getEnvironment() != World.Environment.NORMAL) {
            return false;
        }

        if (config.getDisabledWorlds().contains(world.getName())) {
            return false;
        }

        if (config.isDaytimeOnly() && !MeltUtils.isWithinTimeWindow(world.getTime(), config.getDaytimeStartTick(), config.getDaytimeEndTick())) {
            return false;
        }

        if (!config.isMeltDuringPrecipitation() && (world.hasStorm() || world.isThundering())) {
            return false;
        }

        return true;

    }

    /**
     * Samples random columns in all loaded chunks around the players of a world
     * @return the number of melted blocks
     */
    private static int processWorld(World world) {

        final Config config = SnowMelt.CONFIG;

        final List<Player> players = world.getPlayers();

        if (players.isEmpty()) {
            return 0;
        }

        final int radius = config.getChunkRadius();
        final Set<Long> chunks = getChunks(radius, players);

        final ThreadLocalRandom random = ThreadLocalRandom.current();
        final int samples = config.getSamplesPerChunk();
        final double chance = config.getMeltChance();
        int melted = 0;

        for (long packedChunk : chunks) {

            final int chunkX = MeltUtils.unpackChunkX(packedChunk);
            final int chunkZ = MeltUtils.unpackChunkZ(packedChunk);

            // Never load chunks - only work on what is already loaded
            if (!world.isChunkLoaded(chunkX, chunkZ)) {
                continue;
            }

            for (int i = 0; i < samples; i++) {

                // cheapest check first: the random roll
                if (random.nextDouble() >= chance) {
                    continue;
                }

                final int x = (chunkX << 4) + random.nextInt(16);
                final int z = (chunkZ << 4) + random.nextInt(16);

                if (tryMeltColumn(world, x, z)) {
                    melted++;
                }

            }

        }

        return melted;

    }

    /**
     * Returns a Set of all chunks loaded by players
     * @param radius
     * @param players
     * @return
     */
    private static Set<Long> getChunks(int radius, List<Player> players) {

        final int radiusSquared = radius * radius + radius;
        final Set<Long> chunks = new HashSet<>();

        for (Player player : players) {

            final Location location = player.getLocation();
            final int playerChunkX = location.getBlockX() >> 4;
            final int playerChunkZ = location.getBlockZ() >> 4;

            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {

                    // roughly circular area instead of a square
                    if (dx * dx + dz * dz > radiusSquared) {
                        continue;
                    }

                    chunks.add(MeltUtils.packChunk(playerChunkX + dx, playerChunkZ + dz));

                }
            }

        }

        return chunks;

    }

    /**
     * Tries to melt the top block of one column by one step
     * @return true if something melted
     */
    private static boolean tryMeltColumn(World world, int x, int z) {

        final Config config = SnowMelt.CONFIG;

        final Block top = findTopBlock(world, x, z);

        if (top == null) {
            return false;
        }

        // Check for fusibility
        final FusibleBlock blockType = classify(top.getType());

        if (blockType == null || !isBlockTypeMeltingEnabled(blockType)) {
            return false;
        }

        // Check sky light above
        if (top.getRelative(BlockFace.UP).getLightFromSky() < config.getMinSkyLight()) {
            return false;
        }

        // Check biome melting immunity
        if (config.getImmuneBiomes().contains(biomeKeyAt(world, x, top.getY(), z))) {
            return false;
        }

        // melt one layer
        return melt(top, blockType);

    }

    /**
     * Finds the topmost non-air block of a column.
     * The heightmap value and the block position can be off by one depending on how a block type is treated by the heightmap
     * (like snow layers), so the three positions around the heightmap value are checked from top to bottom.
     * @return the top block or null if the column is empty
     */
    private static Block findTopBlock(World world, int x, int z) {

        final int highest = world.getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING);

        for (int y = highest + 1; y >= highest - 1; y--) {

            if (y < world.getMinHeight() || y >= world.getMaxHeight()) {
                continue;
            }

            final Block block = world.getBlockAt(x, y, z);

            if (!block.getType().isAir()) {
                return block;
            }

        }

        return null;

    }

    /**
     * @return the kind of meltable block or null if the material cannot melt
     */
    public static FusibleBlock classify(Material material) {

        return switch (material) {
            case SNOW -> FusibleBlock.SNOW_LAYER;
            case SNOW_BLOCK -> FusibleBlock.SNOW_BLOCK;
            case ICE -> FusibleBlock.ICE;
            default -> null;
        };

    }

    /**
     * Check with the config if the given block type can melted
     * @param blockType
     * @return
     */
    private static boolean isBlockTypeMeltingEnabled(FusibleBlock blockType) {

        final Config config = SnowMelt.CONFIG;

        return switch (blockType) {
            case SNOW_LAYER -> config.isMeltSnowLayers();
            case SNOW_BLOCK -> config.isMeltSnowBlocks();
            case ICE -> config.isMeltIce();
        };

    }

    /**
     * Melts one step: a snow layer loses one layer (the last one disappears), a snow block becomes 7 layers, ice becomes water.
     * Fires a BlockFadeEvent first (if enabled) so protection plugins can cancel it.
     * @return true if the block was changed
     */
    private static boolean melt(Block block, FusibleBlock kind) {

        final BlockState newState = block.getState();
        final Config config = SnowMelt.CONFIG;

        switch (kind) {

            case SNOW_LAYER -> {

                final Snow snow = (Snow) block.getBlockData();

                if (snow.getLayers() > snow.getMinimumLayers()) {
                    snow.setLayers(snow.getLayers() - 1);
                    newState.setBlockData(snow);
                }
                else {
                    newState.setType(Material.AIR);
                }

            }

            case SNOW_BLOCK -> {

                final Snow snow = (Snow) Material.SNOW.createBlockData();
                snow.setLayers(7);
                newState.setBlockData(snow);

            }

            case ICE -> newState.setType(Material.WATER);

        }

        if (config.isFireBlockFadeEvent()) {

            final BlockFadeEvent event = new BlockFadeEvent(block, newState);
            Bukkit.getPluginManager().callEvent(event);

            if (event.isCancelled()) {
                return false;
            }

            // force = true because the block type changes, applyPhysics = true so neighbours update
            event.getNewState().update(true, true);

        }
        else {

            newState.update(true, true);

        }

        return true;

    }

    /**
     * @return the key of the biome at a position, e.g. "minecraft:old_growth_spruce_taiga"
     */
    public static String biomeKeyAt(World world, int x, int y, int z) {

        return world.getBiome(x, y, z).getKey().toString();

    }

}
