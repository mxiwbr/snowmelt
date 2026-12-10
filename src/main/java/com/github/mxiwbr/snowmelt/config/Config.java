package com.github.mxiwbr.snowmelt.config;

import com.github.mxiwbr.snowmelt.SnowMelt;
import com.github.mxiwbr.snowmelt.exceptions.ConfigLoadingException;
import com.github.mxiwbr.snowmelt.utils.BiomeUtils;
import com.github.mxiwbr.snowmelt.utils.MeltUtils;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Getter
public class Config {

    @Setter
    // enabled status
    private boolean pluginEnabled;
    private boolean enableConsoleLogging;
    private boolean enableAdditionalConsoleLogging;
    private boolean bstatsEnabled;

    private boolean meltSnowLayers;
    private boolean meltSnowBlocks;
    private boolean meltIce;

    private int minSkyLight;
    private boolean daytimeOnly;
    private int daytimeStartTick;
    private int daytimeEndTick;
    private boolean meltDuringPrecipitation;

    private boolean fireBlockFadeEvent;

    private Set<String> immuneBiomes;
    private Set<String> disabledWorlds;

    private int intervalTicks;
    private int chunkRadius;
    private int samplesPerChunk;
    private double meltChance;

    // Is set to true if the config couldn't be loaded and the default values where used
    private boolean loadFailed;

    /**
     * Contains all configuration settings as private variables with getters. The constructor gets all values from the config.yml file or uses defaults, if none could be found.
     */
    public Config() {

        final FileConfiguration config = SnowMelt.INSTANCE.getConfig();

        try {

            load(config);

            this.loadFailed = false;
            SnowMelt.INSTANCE.getLogger().info("Successfully loaded config.yml.");

        } catch (Exception e) {

            SnowMelt.INSTANCE.getLogger().severe("Failed to load config.yml, using default config: " + e.getMessage());
            SnowMelt.INSTANCE.getLogger().severe("If you think that this is a bug, please create an issue: https://github.com/mxiwbr/snowmelt/issues");

            load(loadBundledDefaults());

            this.loadFailed = true;

        }

    }

    /**
     * Reads and validates all values of a configuration. Throws a ConfigLoadingException for the first invalid value.
     */
    private void load(FileConfiguration config) {

        this.pluginEnabled = config.getBoolean("enabled", true);
        this.enableConsoleLogging = readBoolean(config, "console.enable-logging");
        this.enableAdditionalConsoleLogging = readBoolean(config, "console.enable-additional-logging");
        this.bstatsEnabled = readBoolean(config, "bstats.enabled");

        this.meltSnowLayers = readBoolean(config, "melting.snow-layers");
        this.meltSnowBlocks = readBoolean(config, "melting.snow-blocks");
        this.meltIce = readBoolean(config, "melting.ice");

        this.minSkyLight = readInt(config, "melting.min-sky-light", 0, 15);
        this.daytimeOnly = readBoolean(config, "melting.daytime-limit");
        this.daytimeStartTick = readInt(config, "melting.daytime-limit-start-tick", 0, MeltUtils.TICKS_PER_DAY - 1);
        this.daytimeEndTick = readInt(config, "melting.daytime-limit-end-tick", 1, MeltUtils.TICKS_PER_DAY);
        if (this.daytimeStartTick == this.daytimeEndTick) {
            throw new ConfigLoadingException("Error when loading melting.daytime-limit-start-tick / melting.daytime-limit-end-tick. Start and end must not be equal.");
        }
        this.meltDuringPrecipitation = readBoolean(config, "melting.melt-during-precipitation");

        this.fireBlockFadeEvent = readBoolean(config, "fire-block-fade-event");

        this.immuneBiomes = readKeySet(config, "melting.immune-biomes", true);
        this.disabledWorlds = readKeySet(config, "melting.disabled-worlds", false);

        this.intervalTicks = readInt(config, "melting.interval-ticks", 1, 1200);
        this.chunkRadius = readInt(config, "melting.chunk-radius", 1, 32);
        this.samplesPerChunk = readInt(config, "melting.samples-per-chunk", 1, 256);
        this.meltChance = readDouble(config, "melting.melt-chance", 0.0, 1.0);

    }

    private static boolean readBoolean(FileConfiguration config, String path) {

        if (!config.isBoolean(path)) {
            throw new ConfigLoadingException("Error when loading " + path + ". Has to be either true or false.");
        }

        return config.getBoolean(path);

    }

    private static int readInt(FileConfiguration config, String path, int min, int max) {

        if (!config.isInt(path)) {
            throw new ConfigLoadingException("Error when loading " + path + ". Has to be a whole number between " + min + " and " + max + ".");
        }

        final int value = config.getInt(path);

        if (value < min || value > max) {
            throw new ConfigLoadingException("Error when loading " + path + ". Has to be between " + min + " and " + max + " but was " + value + ".");
        }

        return value;

    }

    private static double readDouble(FileConfiguration config, String path, double min, double max) {

        if (!config.isDouble(path) && !config.isInt(path)) {
            throw new ConfigLoadingException("Error when loading " + path + ". Has to be a number between " + min + " and " + max + ".");
        }

        final double value = config.getDouble(path);

        if (value < min || value > max) {
            throw new ConfigLoadingException("Error when loading " + path + ". Has to be between " + min + " and " + max + " but was " + value + ".");
        }

        return value;

    }

    /**
     * Reads a list of strings into an unmodifiable set.
     * @param biomeKeys true: entries are biome keys (normalized + validated), false: entries are used as written (world names)
     */
    private static Set<String> readKeySet(FileConfiguration config, String path, boolean biomeKeys) {

        if (!config.isList(path)) {
            throw new ConfigLoadingException("Error when loading " + path + ". Has to be a list (use [] for an empty list).");
        }

        final Set<String> result = new HashSet<>();

        for (String entry : config.getStringList(path)) {

            if (!biomeKeys) {

                if (entry != null && !entry.isBlank()) {
                    result.add(entry.trim());
                }
                continue;

            }

            final String key = BiomeUtils.normalizeBiomeKey(entry);

            if (key == null) {
                continue;
            }

            if (NamespacedKey.fromString(key) == null) {
                throw new ConfigLoadingException("Error when loading " + path + ". '" + entry + "' is not a valid biome key (example: minecraft:snowy_plains).");
            }

            result.add(key);

        }

        return Collections.unmodifiableSet(result);

    }

    /**
     * Reads the config.yml that is bundled inside the plugin jar
     */
    private static FileConfiguration loadBundledDefaults() {

        try (InputStream stream = SnowMelt.INSTANCE.getResource("config.yml")) {

            if (stream == null) {
                throw new ConfigLoadingException("The bundled config.yml is missing in the plugin jar.");
            }

            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return YamlConfiguration.loadConfiguration(reader);
            }

        } catch (java.io.IOException e) {

            throw new ConfigLoadingException("The bundled config.yml could not be read: " + e.getMessage());

        }

    }

    /**
     * Resets the config.yml to default and automatically applies the new values
     */
    public static void resetConfigFile() {

        // Overwrites config.yml with the bundled one (keeps the comments), then reloads it
        SnowMelt.INSTANCE.saveResource("config.yml", true);
        SnowMelt.INSTANCE.reloadConfig();

        SnowMelt.CONFIG = new Config();

    }

}
