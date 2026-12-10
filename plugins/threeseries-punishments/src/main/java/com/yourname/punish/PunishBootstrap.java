package com.yourname.punish;

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

public class PunishBootstrap implements PluginBootstrap {
    @Override
    public void bootstrap(@NotNull BootstrapContext context) {
        LifecycleEventManager<BootstrapContext> manager = context.getLifecycleManager();
        manager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands c = event.registrar();

            // /ban <player> [duration] [reason]
            c.register(Commands.literal("ban")
                    .requires(s -> s.getSender().hasPermission("threeseries.ban"))
                    .then(Commands.argument("target", ArgumentTypes.players())
                            .then(Commands.argument("duration", ArgumentTypes.word())
                                    .then(Commands.argument("reason", ArgumentTypes.greedyString()).executes(ctx -> executePunish(ctx, Punishment.Type.BAN, true)))
                                    .executes(ctx -> executePunish(ctx, Punishment.Type.BAN, true, false)))
                            .executes(ctx -> executePunish(ctx, Punishment.Type.BAN, false)))
                    .build(), "Ban a player", List.of());

            // /mute <player> [duration] [reason]
            c.register(Commands.literal("mute")
                    .requires(s -> s.getSender().hasPermission("threeseries.mute"))
                    .then(Commands.argument("target", ArgumentTypes.players())
                            .then(Commands.argument("duration", ArgumentTypes.word())
                                    .then(Commands.argument("reason", ArgumentTypes.greedyString()).executes(ctx -> executePunish(ctx, Punishment.Type.MUTE, true)))
                                    .executes(ctx -> executePunish(ctx, Punishment.Type.MUTE, true, false)))
                            .executes(ctx -> executePunish(ctx, Punishment.Type.MUTE, false)))
                    .build(), "Mute a player", List.of());

            // /warn <player> [reason]
            c.register(Commands.literal("warn")
                    .requires(s -> s.getSender().hasPermission("threeseries.warn"))
                    .then(Commands.argument("target", ArgumentTypes.players())
                            .then(Commands.argument("reason", ArgumentTypes.greedyString()).executes(ctx -> executePunish(ctx, Punishment.Type.WARN, false)))
                            .executes(ctx -> executePunish(ctx, Punishment.Type.WARN, false)))
                    .build(), "Warn a player", List.of());

            // /kick <player> [reason]
            c.register(Commands.literal("kick")
                    .requires(s -> s.getSender().hasPermission("threeseries.kick"))
                    .then(Commands.argument("target", ArgumentTypes.players())
                            .then(Commands.argument("reason", ArgumentTypes.greedyString()).executes(ctx -> executePunish(ctx, Punishment.Type.KICK, false)))
                            .executes(ctx -> executePunish(ctx, Punishment.Type.KICK, false)))
                    .build(), "Kick a player", List.of());

            // /punishments <player>
            c.register(Commands.literal("punishments")
                    .requires(s -> s.getSender().hasPermission("threeseries.punishments.view"))
                    .then(Commands.argument("target", ArgumentTypes.players()).executes(ctx -> {
                        var r = ctx.getArgument("target", PlayerSelectorArgumentResolver.class);
                        for (Player t : r.resolve(ctx.getSource())) {
                            var history = PunishPlugin.getInstance().getPunishments().getHistory(t.getUniqueId());
                            ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize("<gray>History for <white>" + t.getName() + "<gray>: <white>" + history.size() + " entries."));
                            for (var p : history) {
                                ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize(
                                        "<gray>#" + p.getId() + " <white>" + p.getType() + "<gray> — " + p.getReason() +
                                                (p.isActive() ? " <green>(active)" : " <red>(inactive)")));
                            }
                        }
                        return 1;
                    }))
                    .build(), "View punishment history", List.of("history"));
        });
    }

    private static int executePunish(io.papermc.paper.command.brigadier.CommandSourceStack.CommandContextAdapter<?> ctx,
                                     Punishment.Type type, boolean hasDuration) {
        return executePunish(ctx, type, hasDuration, true);
    }

    // Workaround — Brigadier context is generic; we access via reflection-free approach:
    @SuppressWarnings("unchecked")
    private static int executePunish(Object ctxObj, Punishment.Type type, boolean hasDuration, boolean hasReason) {
        // Use reflection-free direct access via cast to the concrete context type used by Paper.
        var ctx = (com.mojang.brigadier.context.CommandContext<io.papermc.paper.command.brigadier.CommandSourceStack>) ctxObj;
        var sender = ctx.getSource().getSender();
        try {
            var resolver = ctx.getArgument("target", PlayerSelectorArgumentResolver.class);
            var targets = resolver.resolve(ctx.getSource());
            Duration dur = null;
            if (hasDuration) {
                String d = ctx.getArgument("duration", String.class);
                dur = PunishmentManager.parseDuration(d);
                if (d != null && d.equalsIgnoreCase("perm")) dur = null;
            }
            String reason;
            if (hasReason) {
                try { reason = ctx.getArgument("reason", String.class); }
                catch (Exception e) { reason = "No reason specified."; }
            } else {
                reason = "No reason specified.";
            }
            UUID issuer = sender instanceof Player p ? p.getUniqueId() : null;
            var mgr = PunishPlugin.getInstance().getPunishments();
            for (Player target : targets) {
                Punishment p = mgr.create(target.getUniqueId(), issuer, type, reason, dur);
                if (p == null) continue;
                PunishPlugin.getInstance().getDiscord().publish(p);
                sender.sendMessage(MiniMessage.miniMessage().deserialize("<green>" + type.name() + " applied to <white>" + target.getName() + "<green>."));
                switch (type) {
                    case BAN -> target.kick(net.kyori.adventure.text.Component.text("You have been banned: " + reason));
                    case KICK -> target.kick(net.kyori.adventure.text.Component.text("Kicked: " + reason));
                    case MUTE -> target.sendMessage(MiniMessage.miniMessage().deserialize("<red>You have been muted: <white>" + reason));
                    case WARN -> target.sendMessage(MiniMessage.miniMessage().deserialize("<yellow><bold>WARNING:</bold> <white>" + reason));
                }
            }
        } catch (Exception e) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Failed: " + e.getMessage()));
            return 0;
        }
        return 1;
    }

    @Override public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) { return PluginBootstrap.super.createPlugin(context); }
}
