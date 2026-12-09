package com.github.mxiwbr.snowmelt.config;

import com.github.mxiwbr.snowmelt.SnowMelt;
import com.github.mxiwbr.snowmelt.exceptions.ConfigLoadingException;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Set;

@Getter
public class Config {

    @Setter
    // enabled status
    private boolean pluginEnabled;
    private boolean enableConsoleLogging;
    private boolean enableAdditionalConsoleLogging;
    private boolean bstatsEnabled;

    // Is set to true if the config couldn't be loaded and the default values where used
    private boolean loadFailed;

    /**
     * Contains all configuration settings as private variables with getters. The constructor gets all values from the config.yml file or uses defaults, if none could be found.
     */
    public Config() {

        final FileConfiguration config = SnowMelt.INSTANCE.getConfig();

        try {

            // enabled status
            this.pluginEnabled = config.getBoolean("enabled");

            if (!config.isBoolean("console.enable-logging")) {
                throw new ConfigLoadingException("Error when loading console.enable-logging. Has to be either true or false.");
            }
            this.enableConsoleLogging = config.getBoolean("console.enable-logging");

            if (!config.isBoolean("console.enable-additional-logging")) {
                throw new ConfigLoadingException("Error when loading console.enable-additional-logging. Has to be either true or false.");
            }
            this.enableAdditionalConsoleLogging = config.getBoolean("console.enable-additional-logging");

            if (!config.isBoolean("bstats.enabled")) {
                throw new ConfigLoadingException("Error when loading bstats.enabled. Has to be either true or false.");
            }
            this.bstatsEnabled = config.getBoolean("bstats.enabled");

            this.loadFailed = false;
            SnowMelt.INSTANCE.getLogger().info("Successfully loaded config.yml.");

        // Set to defaults if config couldn't be loaded
        } catch (Exception e) {

            SnowMelt.INSTANCE.getLogger().severe("Failed to load config.yml, using default config: " + e.getMessage());
            SnowMelt.INSTANCE.getLogger().severe("If you think that this is a bug, please create an issue: https://github.com/mxiwbr/capture-bioms/issues");

            this.pluginEnabled = true;
            this.enableConsoleLogging = true;
            this.enableAdditionalConsoleLogging = false;
            this.bstatsEnabled = true;

            this.loadFailed = true;

        }

    }

    /**
     * Resets the config.yml to default and automatically applies the new values
     */
    public static void resetConfigFile() {

        SnowMelt.CONFIG.pluginEnabled = true;
        SnowMelt.CONFIG.enableConsoleLogging = true;
        SnowMelt.CONFIG.enableAdditionalConsoleLogging = false;
        SnowMelt.CONFIG.bstatsEnabled = true;
        SnowMelt.CONFIG.loadFailed = false;

        SnowMelt.INSTANCE.getConfig().set("enabled", true);
        SnowMelt.INSTANCE.getConfig().set("console.enable-logging", true);
        SnowMelt.INSTANCE.getConfig().set("console.enable-additional-logging", false);
        SnowMelt.INSTANCE.getConfig().set("bstats.enabled", true);

        SnowMelt.INSTANCE.saveConfig();

    }

}
