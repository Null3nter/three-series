package com.yourname.chat;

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

public class ChatBootstrap implements PluginBootstrap {
    @Override
    public void bootstrap(@NotNull BootstrapContext context) {
        LifecycleEventManager<BootstrapContext> manager = context.getLifecycleManager();
        manager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            commands.register(
                    Commands.literal("chat")
                            .then(Commands.literal("reload").requires(s -> s.getSender().hasPermission("threeseries.chat.reload")).executes(ctx -> {
                                ChatPlugin.getInstance().reload();
                                ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize("<green>Chat config reloaded."));
                                return 1;
                            }))
                            .then(Commands.literal("toggle").executes(ctx -> {
                                if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                                ChatSettings s = ChatSettings.getOrCreate(p);
                                s.setChatEnabled(!s.isChatEnabled());
                                p.sendMessage(MiniMessage.miniMessage().deserialize(s.isChatEnabled() ? "<green>Chat enabled." : "<red>Chat muted."));
                                return 1;
                            }))
                            .build(),
                    "Chat settings",
                    java.util.List.of()
            );
        });
    }
    @Override public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) { return PluginBootstrap.super.createPlugin(context); }
}
