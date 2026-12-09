package com.github.mxiwbr.template.registries;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.github.mxiwbr.template.Template;
import com.github.mxiwbr.template.commands.CommandActions;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.entity.Player;

public class CommandRegistry {

    // Name of the root command /<plugin name from plugin.yml>
    // Whitespaces are removed (can be replaced by other characters)
    public static final String rootCommandName = Template.pluginName.replace(" ", "").toLowerCase();

    /**
     * Registers all commands by the plugin
     */
    public static void registerCommands() {

        Template.INSTANCE.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {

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
                    .executes(ctx -> {

                        Player player = (Player) ctx.getSource().getSender();
                        CommandActions.commandHelp(player);
                        return 1;

                    }));

            // Lets a user get the current plugin version and informs about updates
            rootCommand.then(Commands.literal("version")
                    // require operator permission
                    .requires(src -> src.getSender() instanceof Player player && player.isOp())
                    .executes(ctx -> {

                        Player player = (Player) ctx.getSource().getSender();
                        CommandActions.commandVersion(player);
                        return 1;

                    }));

            // Reloads the plugin's config
            rootCommand.then(Commands.literal("reloadconfig")
                    // require operator permission
                    .requires(src -> src.getSender() instanceof Player player && player.isOp())
                    .executes(ctx -> {

                        Player player = (Player) ctx.getSource().getSender();
                        CommandActions.commandReloadConfig(player);
                        return 1;

                    }));

            rootCommand.then(Commands.literal("resetconfig")
                    // require operator permission
                    .requires(src -> src.getSender() instanceof Player player && player.isOp())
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

            // register commands
            event.registrar().register(rootCommand.build());

        });

    }

}
