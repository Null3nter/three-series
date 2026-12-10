package com.yourname.examplemodule;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.player.ThreeSeriesPlayer;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Collections;

/**
 * Bootstrap class for ExampleModule.
 * Uses Paper's modern LifecycleEvents to register commands via Brigadier.
 */
public class ExampleModuleBootstrap implements PluginBootstrap {

    @Override
    public void bootstrap(@NotNull BootstrapContext context) {
        LifecycleEventManager<BootstrapContext> manager = context.getLifecycleManager();

        // Register commands using the modern Brigadier API
        manager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            final Commands commands = event.registrar();
            final MiniMessage mm = MiniMessage.miniMessage();

            // Register the /hello command
            // Commands.literal() and Commands.argument() are STATIC methods on the
            // Commands interface — they MUST be called on the type qualifier, not an instance.
            commands.register(
                    Commands.literal("hello")
                            .executes(ctx -> {
                                // ctx.getSource() returns CommandSourceStack
                                // CommandSourceStack.getSender() returns the command sender directly
                                if (!(ctx.getSource().getSender() instanceof Player player)) {
                                    ctx.getSource().getSender().sendMessage(
                                            mm.deserialize("<red>This command can only be run by a player!")
                                    );
                                    return 0;
                                }
                                return executeHello(player);
                            })
                            .then(Commands.argument("target",
                                            ArgumentTypes.players())
                                    .requires(source -> source.getSender().hasPermission("examplemodule.hello.others"))
                                    .executes(ctx -> {
                                        PlayerSelectorArgumentResolver resolver = ctx.getArgument("target",
                                                PlayerSelectorArgumentResolver.class);
                                        Collection<Player> targets = resolver.resolve(ctx.getSource());
                                        int count = 0;
                                        for (Player target : targets) {
                                            count += executeHello(target);
                                        }
                                        ctx.getSource().getSender().sendMessage(
                                                mm.deserialize("<green>Sent hello to " + count + " player(s).")
                                        );
                                        return count;
                                    })
                            )
                            .build(),
                    "Says hello using ThreeSeries API",
                    Collections.singletonList("hi")
            );
        });
    }

    /**
     * Executes the hello command logic for a given player.
     *
     * @param player The target player
     * @return 1 for success
     */
    private int executeHello(@NotNull Player player) {
        // Access the ThreeSeries API via ServicesManager
        ThreeSeriesAPI api = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);

        if (api == null) {
            player.sendMessage(MiniMessage.miniMessage().deserialize(
                    "<red>ThreeSeries API is not available!")
            );
            return 0;
        }

        // Get the player's ThreeSeries profile
        ThreeSeriesPlayer profile = api.getPlayer(player);

        if (profile == null) {
            api.sendMessage(player, "<red>Your profile could not be loaded. Please try again.");
            return 0;
        }

        // Send a formatted message using the core's MiniMessage utility
        String message = "<gold>Hello, <yellow>" + player.getName() + "<gold>! " +
                "Your profile shows you first joined on <green>" +
                java.time.Instant.ofEpochMilli(profile.getFirstJoinTime()) +
                "<gold> and have played for <aqua>" +
                formatPlayTime(profile.getPlayTimeMillis()) + "<gold>.";

        api.sendMessage(player, message);
        return 1;
    }

    /**
     * Formats play time in milliseconds to a human-readable string.
     */
    private @NotNull String formatPlayTime(long millis) {
        if (millis < 1000) return "just joined";
        long seconds = millis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        if (days > 0) return days + "d " + (hours % 24) + "h";
        if (hours > 0) return hours + "h " + (minutes % 60) + "m";
        if (minutes > 0) return minutes + "m " + (seconds % 60) + "s";
        return seconds + "s";
    }

    @Override
    public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) {
        return PluginBootstrap.super.createPlugin(context);
    }
}
