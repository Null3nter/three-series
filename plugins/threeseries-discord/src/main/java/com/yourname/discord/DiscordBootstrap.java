package com.yourname.discord;

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class DiscordBootstrap implements PluginBootstrap {
    @Override
    public void bootstrap(@NotNull BootstrapContext context) {
        LifecycleEventManager<BootstrapContext> manager = context.getLifecycleManager();
        manager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            commands.register(Commands.literal("link")
                    .executes(ctx -> {
                        if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                        DiscordPlugin plugin = DiscordPlugin.getInstance();
                        if (plugin == null || plugin.getLinks() == null) {
                            ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize("<red>Discord bridge not ready."));
                            return 0;
                        }
                        if (plugin.getLinks().isLinked(p.getUniqueId())) {
                            ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize("<green>You are already linked."));
                            return 1;
                        }
                        String code = plugin.getLinks().generateCode(p);
                        p.sendMessage(MiniMessage.miniMessage().deserialize(
                                "<gray>Your link code is: <yellow><bold>" + code + "</bold>\n" +
                                        "<gray>DM this code to the bot, or use <yellow>/link " + code + "<gray> in Discord."));
                        return 1;
                    })
                    .build(), "Link your Minecraft account to Discord", java.util.List.of());
        });
    }

    @Override public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) { return PluginBootstrap.super.createPlugin(context); }
}
