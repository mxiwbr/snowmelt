package com.github.mxiwbr.snowmelt.registries;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.github.mxiwbr.snowmelt.SnowMelt;
import com.github.mxiwbr.snowmelt.commands.CommandActions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.entity.Player;

public class CommandRegistry {

    // Name of the root command /<plugin name from plugin.yml>
    // Whitespaces are removed (can be replaced by other characters)
    public static final String rootCommandName = SnowMelt.pluginName.replace(" ", "").toLowerCase();

    /**
     * Registers all commands by the plugin
     */
    public static void registerCommands() {

        SnowMelt.INSTANCE.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {

            // Root Command /<plugin name from plugin.yml>
            // Whitespaces are replaced by hyphens
            LiteralArgumentBuilder<CommandSourceStack> rootCommand
                    = Commands.literal(rootCommandName);

            rootCommand.then(Commands.literal("disable")
                    // require operator permission
                    .requires(src -> src.getSender() instanceof Player player && player.isOp())
                    .executes(ctx -> {

                        CommandActions.commandDisable((Player) ctx.getSource().getSender());
                        return 1;

                    }));

            rootCommand.then(Commands.literal("enable")
                    // require operator permission
                    .requires(src -> src.getSender() instanceof Player player && player.isOp())
                    .executes(ctx -> {

                        CommandActions.commandEnable((Player) ctx.getSource().getSender());
                        return 1;

                    }));

            rootCommand.then(Commands.literal("help")
                    .requires(src -> src.getSender().isOp())
                    .executes(ctx -> {

                        CommandActions.commandHelp((Player) ctx.getSource().getSender());
                        return 1;

                    }));

            // Lets a user get the current plugin version and informs about updates
            rootCommand.then(Commands.literal("version")
                    // require operator permission
                    .requires(src -> src.getSender().isOp())
                    .executes(ctx -> {

                        CommandActions.commandVersion((Player) ctx.getSource().getSender());
                        return 1;

                    }));

            // Reloads the plugin's config
            rootCommand.then(Commands.literal("reloadconfig")
                    // require operator permission
                    .requires(src -> src.getSender().isOp())
                    .executes(ctx -> {

                        CommandActions.commandReloadConfig((Player) ctx.getSource().getSender());
                        return 1;

                    }));

            rootCommand.then(Commands.literal("resetconfig")
                    // require operator permission
                    .requires(src -> src.getSender().isOp())
                    .executes(ctx -> {

                        CommandActions.commandResetConfig((Player) ctx.getSource().getSender(), false);
                        return 1;
                    })

                    .then(Commands.literal("confirm")
                            .executes(ctx -> {

                                CommandActions.commandResetConfig((Player) ctx.getSource().getSender(), true);
                                return 1;
                            })
                    )
            );

            LiteralArgumentBuilder<CommandSourceStack> biomeCommand = Commands.literal("biome")
                    .executes(ctx -> {

                        if (!(ctx.getSource().getSender() instanceof Player player)) {
                            return 0;
                        }

                        CommandActions.commandBiome(player);
                        return 1;

                    });

            // register commands
            event.registrar().register(rootCommand.build());
            event.registrar().register(biomeCommand.build());

        });

    }

}
