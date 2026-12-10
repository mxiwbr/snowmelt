package com.github.mxiwbr.snowmelt.commands;

import com.github.mxiwbr.snowmelt.SnowMelt;
import com.github.mxiwbr.snowmelt.config.Config;
import com.github.mxiwbr.snowmelt.registries.CommandRegistry;
import com.github.mxiwbr.snowmelt.services.MeltService;
import com.github.mxiwbr.snowmelt.services.UpdateService;
import com.github.mxiwbr.snowmelt.utils.BiomeUtils;
import com.github.mxiwbr.snowmelt.utils.ConsoleUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.apache.commons.text.WordUtils;
import org.bukkit.Color;
import org.bukkit.block.data.type.Snow;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.File;

import static com.github.mxiwbr.snowmelt.utils.ConsoleUtils.log;

/**
 * The class where all logic of the plugin's commands are located
 */
public class CommandActions {

    /**
     * The plugin prefix in front of every message: "[SnowMelt] " (bold, green)
     */
    private static Component prefix() {

        return Component.text("[" + SnowMelt.pluginName + "] ", NamedTextColor.AQUA, TextDecoration.BOLD);

    }

    /**
     * A plugin message: prefix + text in the given color (the text itself is not bold)
     */
    public static Component message(String text, NamedTextColor color) {

        return prefix().append(Component.text(text, color).decorationIfAbsent(TextDecoration.BOLD, TextDecoration.State.FALSE));

    }

    /**
     * Component of a clickable command suggestion, e.g. "/snowmelt resetconfig"
     */
    private static Component commandSuggestion(String command) {

        return Component.text(command, NamedTextColor.YELLOW)
                .clickEvent(ClickEvent.suggestCommand(command))
                .hoverEvent(Component.text("Click to insert command", NamedTextColor.YELLOW))
                .decorationIfAbsent(TextDecoration.BOLD, TextDecoration.State.FALSE);

    }

    /**
     * Actions of the help command
     * @param sender
     */
    public static void commandHelp(CommandSender sender) {

        sender.sendMessage(Component.text("=== " + SnowMelt.pluginName + " Commands ===", NamedTextColor.AQUA, TextDecoration.BOLD));
        sender.sendMessage(Component.text(""));
        sender.sendMessage(Component.text("/" + CommandRegistry.rootCommandName + " disable", NamedTextColor.RED)
                .append(Component.text(" - Disables the plugin", NamedTextColor.WHITE)));
        sender.sendMessage(Component.text("/" + CommandRegistry.rootCommandName + " enable", NamedTextColor.GREEN)
                .append(Component.text(" - Enables the plugin", NamedTextColor.WHITE)));
        sender.sendMessage(Component.text("/biome", NamedTextColor.GOLD)
                .append(Component.text(" - Shows the biome at your position", NamedTextColor.WHITE)));
        sender.sendMessage(Component.text("/" + CommandRegistry.rootCommandName + " version", NamedTextColor.AQUA)
                .append(Component.text(" - Shows the current plugin version in the chat and checks for updates", NamedTextColor.WHITE)));
        sender.sendMessage(Component.text("/" + CommandRegistry.rootCommandName + " reloadconfig", NamedTextColor.BLUE)
                .append(Component.text(" - Reloads the plugin's config", NamedTextColor.WHITE)));
        sender.sendMessage(Component.text("/" + CommandRegistry.rootCommandName + " resetconfig", NamedTextColor.DARK_RED)
                .append(Component.text(" - Resets the plugin’s config and automatically reloads it", NamedTextColor.WHITE)));

    }

    /**
     * Actions of the version command
     * @param sender
     */
    public static void commandVersion(CommandSender sender) {

        try {

            SnowMelt.newVersionAvailable = UpdateService.checkForUpdates();

            sender.sendMessage(message("You are using version " + SnowMelt.INSTANCE.getPluginMeta().getVersion() + " of this plugin. "
                    + (!SnowMelt.newVersionAvailable
                    ? "You're up-to-date!"
                    : "There is a new version available: " + UpdateService.getLatestVersion().get("version_number").getAsString()), NamedTextColor.GRAY));

        } catch (Exception e) {

            sender.sendMessage(message("Something went wrong while executing the command ", NamedTextColor.RED)
                    .append(Component.text("/" + CommandRegistry.rootCommandName + " version", NamedTextColor.YELLOW))
                    .append(Component.text(". Please check the server logs for more detailed information.", NamedTextColor.RED)));

            log("Failed to execute /" + CommandRegistry.rootCommandName + " version for player " + sender.getName() + ": " + e.getMessage(), ConsoleUtils.LogType.SEVERE);

        }

    }

    /**
     * Actions of the /snowmelt update command
     * @param restart Whether the server should be restarted automatically after installing the update
     */
    public static void commandUpdatePlugin(CommandSender sender, boolean restart) {

        try {

            SnowMelt.newVersionAvailable = UpdateService.checkForUpdates();

            if (!SnowMelt.newVersionAvailable) {

                sender.sendMessage(message("There are no updates available - you're up-to-date!", NamedTextColor.GRAY));

                return;

            }

            UpdateService.update(sender, restart);

        } catch (Exception e) {

            sender.sendMessage(Component.text("Something went wrong while executing the command ", NamedTextColor.RED)
                    .append(Component.text("/snowmelt update", NamedTextColor.YELLOW))
                    .append(Component.text(". Please check the server logs for more detailed information.", NamedTextColor.RED)));

            log("Failed to execute /snowmelt update for player " + sender.getName() + ": " + e.getMessage(), ConsoleUtils.LogType.SEVERE);

        }

    }

    /**
     * Actions of the enable command: Enables the plugin
     */
    public static void commandEnable(CommandSender sender) {

        SnowMelt.CONFIG.setPluginEnabled(true);
        SnowMelt.INSTANCE.getConfig().set("enabled", true);
        SnowMelt.INSTANCE.saveConfig();

        sender.sendMessage(message("The plugin was enabled.", NamedTextColor.GREEN));

        log("The plugin was enabled by " + sender.getName(), ConsoleUtils.LogType.ADDITIONAL_INFO);

    }

    /**
     * Actions of the disable command: Disables the plugin
     */
    public static void commandDisable(CommandSender sender) {

        SnowMelt.CONFIG.setPluginEnabled(false);
        SnowMelt.INSTANCE.getConfig().set("enabled", false);
        SnowMelt.INSTANCE.saveConfig();

        sender.sendMessage(message("The plugin was disabled.", NamedTextColor.RED));

        log("The plugin was disabled by " + sender.getName(), ConsoleUtils.LogType.ADDITIONAL_INFO);

    }

    /**
     * Reload the config
     * @param sender
     */
    public static void commandReloadConfig(CommandSender sender) {

        sender.sendMessage(message("Reloading config...", NamedTextColor.AQUA));

        log("Reloading config...", ConsoleUtils.LogType.ADDITIONAL_INFO);

        if (!(new File(SnowMelt.INSTANCE.getDataFolder(), "config.yml").exists())) {

            sender.sendMessage(message("No config.yml file could be found! Please use ", NamedTextColor.RED)
                    .append(commandSuggestion("/" + CommandRegistry.rootCommandName + " resetconfig"))
                    .append(Component.text(" to create a new one.", NamedTextColor.RED)
                            .decorationIfAbsent(TextDecoration.BOLD, TextDecoration.State.FALSE)));

            log("An error occurred when reloading the config: No config.yml file could be found!", ConsoleUtils.LogType.SEVERE);

            return;

        }

        SnowMelt.INSTANCE.reloadConfig();
        SnowMelt.CONFIG = new Config();

        MeltService.restart();

        if (SnowMelt.CONFIG.isLoadFailed()) {

            sender.sendMessage(message("Reload of config failed! Please check the server log for more information.", NamedTextColor.RED));

        }
        else {

            sender.sendMessage(message("Successfully reloaded the config!", NamedTextColor.GREEN));
            log("Successfully reloaded the config!", ConsoleUtils.LogType.ADDITIONAL_INFO);

        }

    }

    /**
     * Reset the config to its default values
     * @param sender
     */
    public static void commandResetConfig(CommandSender sender, boolean confirmed) {

        if (!confirmed) {
            sender.sendMessage(message("Warning: This will reset all values in config.yml! Use ", NamedTextColor.RED)
                    .append(commandSuggestion("/" + CommandRegistry.rootCommandName + " resetconfig confirm"))
                    .append(Component.text(" to proceed.", NamedTextColor.RED)
                            .decorationIfAbsent(TextDecoration.BOLD, TextDecoration.State.FALSE)));
        }
        else {
            Config.resetConfigFile();
            MeltService.restart();
            sender.sendMessage(message("The config has been reset and reloaded successfully.", NamedTextColor.GREEN));
            log("The config has been reset by " + sender.getName(), ConsoleUtils.LogType.INFO);
        }

    }

    /**
     * Writes the biome in which the executing player is standing in the chat
     * @param player
     */
    public static void commandBiome(Player player) {

        String biomeName = player.getLocation().getWorld().getBiome(player.getLocation()).getKey().getKey();
        Color biomeColor = BiomeUtils.getBiomeColor(biomeName);

        // Color of the biomeName in the chat
        TextColor textColor = NamedTextColor.WHITE;
        // Use the biomeName's color if supported by the plugin, otherwise WHITE
        if (biomeColor != null) {

            textColor = TextColor.color(
                    biomeColor.getRed(),
                    biomeColor.getGreen(),
                    biomeColor.getBlue()
            );
        }

        player.sendMessage(Component.text("You are currently standing in: ", NamedTextColor.GRAY)
                .append(Component.text(WordUtils.capitalizeFully(biomeName.replace("_", " ")), textColor)));

    }

}
