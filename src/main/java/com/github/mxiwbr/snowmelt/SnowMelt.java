package com.github.mxiwbr.snowmelt;

import com.github.mxiwbr.snowmelt.config.Config;
import com.github.mxiwbr.snowmelt.listeners.EntityListener;
import com.github.mxiwbr.snowmelt.registries.CommandRegistry;
import com.github.mxiwbr.snowmelt.services.MeltService;
import com.github.mxiwbr.snowmelt.services.UpdateService;
import com.github.mxiwbr.snowmelt.utils.ConsoleUtils;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

import static com.github.mxiwbr.snowmelt.utils.ConsoleUtils.log;

public final class SnowMelt extends JavaPlugin {

    // Console logger
    public static Logger LOGGER;

    public static SnowMelt INSTANCE;
    public static Config CONFIG;
    public static Boolean newVersionAvailable;

    public static String pluginName;

    @Override
    public void onEnable() {

        // Global plugin instance object
        INSTANCE = this;

        pluginName = this.getName();

        this.getLogger().info("Loading config.yml...");
        // creates a default config.yml if there is none
        this.saveDefaultConfig();
        // Loads config defaults from plugin resource
        getConfig().options().copyDefaults(true);
        // writes missing config options
        saveConfig();
        // Creates a config object to get config values
        CONFIG = new Config();

        // Set logger object to log from other classes
        LOGGER = getLogger();
        log("Enabled!", ConsoleUtils.LogType.INFO);

        // bStats - only if enabled in config (default)
        if (CONFIG.isBstatsEnabled()) {

            try {

                final int bStatsPluginId = 35949;
                Metrics bStatsMetrics = new Metrics(this, bStatsPluginId);

            }
            catch (Exception e) {

                log("An error occurred while trying to establish bStats connection: " + e.getMessage(), ConsoleUtils.LogType.WARNING);

            }
        }

        newVersionAvailable = UpdateService.checkForUpdates();

        // Register EntityListener
        getServer().getPluginManager().registerEvents(new EntityListener(), this);

        CommandRegistry.registerCommands();

        // Starts the repeating melt task
        MeltService.start();

    }

    @Override
    public void onDisable() {
        MeltService.stop();
    }
}
