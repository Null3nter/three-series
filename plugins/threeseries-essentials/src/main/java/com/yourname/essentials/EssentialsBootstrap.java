package com.yourname.essentials;

import com.mojang.brigadier.arguments.StringArgumentType;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.bootstrap.PluginProviderContext;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class EssentialsBootstrap implements PluginBootstrap {
    @Override
    public void bootstrap(@NotNull BootstrapContext context) {
        LifecycleEventManager<BootstrapContext> manager = context.getLifecycleManager();
        manager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();

            commands.register(Commands.literal("home")
                    .executes(ctx -> { cmdHome(ctx.getSource().getSender(), null); return 1; })
                    .then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                        cmdHome(ctx.getSource().getSender(), ctx.getArgument("name", String.class));
                        return 1;
                    })).build(), "Teleport to a home", List.of("homes"));

            commands.register(Commands.literal("sethome")
                    .then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                        if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                        boolean ok = EssentialsPlugin.getInstance().getHomes().setHome(p, ctx.getArgument("name", String.class));
                        p.sendMessage(MiniMessage.miniMessage().deserialize(ok ? "<green>Home set!" : "<red>You reached your home limit."));
                        return ok ? 1 : 0;
                    })).build(), "Set a home", List.of());

            commands.register(Commands.literal("delhome")
                    .then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                        if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                        boolean ok = EssentialsPlugin.getInstance().getHomes().deleteHome(p, ctx.getArgument("name", String.class));
                        p.sendMessage(MiniMessage.miniMessage().deserialize(ok ? "<green>Home deleted." : "<red>Home not found."));
                        return 1;
                    })).build(), "Delete a home", List.of());

            commands.register(Commands.literal("warp")
                    .then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                        cmdWarp(ctx.getSource().getSender(), ctx.getArgument("name", String.class));
                        return 1;
                    })).build(), "Teleport to a warp", List.of("warps"));

            commands.register(Commands.literal("setwarp")
                    .requires(s -> s.getSender().hasPermission("threeseries.warp.admin"))
                    .then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                        if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                        EssentialsPlugin.getInstance().getWarps().setWarp(ctx.getArgument("name", String.class), p.getLocation());
                        p.sendMessage(MiniMessage.miniMessage().deserialize("<green>Warp set!"));
                        return 1;
                    })).build(), "Set a warp (admin)", List.of());

            commands.register(Commands.literal("spawn")
                    .executes(ctx -> { cmdSpawn(ctx.getSource().getSender()); return 1; })
                    .build(), "Teleport to spawn", List.of());

            commands.register(Commands.literal("tpa")
                    .then(Commands.argument("target", ArgumentTypes.player()).executes(ctx -> {
                        if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                        PlayerSelectorArgumentResolver r = ctx.getArgument("target", PlayerSelectorArgumentResolver.class);
                        for (Player target : r.resolve(ctx.getSource())) {
                            EssentialsPlugin.getInstance().getTpa().create(p, target);
                            EssentialsPlugin.getInstance().getCore().getMessenger().send(p, "<green>TPA request sent to <white>" + target.getName() + "<green>.");
                            EssentialsPlugin.getInstance().getCore().getMessenger().send(target,
                                    "<yellow>" + p.getName() + "<gray> wants to teleport to you. <green>/tpaccept<gray> or <red>/tpdeny<gray>.");
                        }
                        return 1;
                    })).build(), "Request to teleport to a player", List.of());

            commands.register(Commands.literal("tpaccept").executes(ctx -> {
                if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                var req = EssentialsPlugin.getInstance().getTpa().consume(p);
                if (req == null) { p.sendMessage(MiniMessage.miniMessage().deserialize("<red>No pending TPA.")); return 0; }
                Player from = Bukkit.getPlayer(req.from);
                if (from == null || !from.isOnline()) { p.sendMessage(MiniMessage.miniMessage().deserialize("<red>Player offline.")); return 0; }
                EssentialsPlugin.getInstance().getTeleport().countdownThenTeleport(from, p.getLocation(), p.getName() + " (TPA)");
                return 1;
            }).build(), "Accept a TPA", List.of());

            commands.register(Commands.literal("tpdeny").executes(ctx -> {
                if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                var req = EssentialsPlugin.getInstance().getTpa().consume(p);
                if (req == null) { p.sendMessage(MiniMessage.miniMessage().deserialize("<red>No pending TPA.")); return 0; }
                Player from = Bukkit.getPlayer(req.from);
                if (from != null && from.isOnline()) {
                    EssentialsPlugin.getInstance().getCore().getMessenger().send(from, "<red>" + p.getName() + "<red> denied your TPA request.");
                }
                p.sendMessage(MiniMessage.miniMessage().deserialize("<red>TPA denied."));
                return 1;
            }).build(), "Deny a TPA", List.of());
        });
    }

    private void cmdHome(CommandSender sender, String name) {
        if (!(sender instanceof Player p)) return;
        var homes = EssentialsPlugin.getInstance().getHomes().getHomes(p);
        if (name == null) {
            if (homes.isEmpty()) { p.sendMessage(MiniMessage.miniMessage().deserialize("<gray>You have no homes. Use <yellow>/sethome <name><gray>.")); return; }
            name = homes.keySet().iterator().next();
        }
        Location loc = homes.get(name);
        if (loc == null) { p.sendMessage(MiniMessage.miniMessage().deserialize("<red>Home '" + name + "' not found.")); return; }
        EssentialsPlugin.getInstance().getTeleport().countdownThenTeleport(p, loc, "home '" + name + "'");
    }

    private void cmdWarp(CommandSender sender, String name) {
        if (!(sender instanceof Player p)) return;
        Location loc = EssentialsPlugin.getInstance().getWarps().getWarp(name);
        if (loc == null) { p.sendMessage(MiniMessage.miniMessage().deserialize("<red>Warp '" + name + "' not found.")); return; }
        EssentialsPlugin.getInstance().getTeleport().countdownThenTeleport(p, loc, "warp '" + name + "'");
    }

    private void cmdSpawn(CommandSender sender) {
        if (!(sender instanceof Player p)) return;
        var cfg = EssentialsPlugin.getInstance().getConfig();
        var world = Bukkit.getWorld(cfg.getString("essentials.spawn.world", "world"));
        if (world == null) { p.sendMessage(MiniMessage.miniMessage().deserialize("<red>Spawn world not found.")); return; }
        Location spawn = new Location(world,
                cfg.getDouble("essentials.spawn.x"), cfg.getDouble("essentials.spawn.y"), cfg.getDouble("essentials.spawn.z"),
                (float) cfg.getDouble("essentials.spawn.yaw"), (float) cfg.getDouble("essentials.spawn.pitch"));
        EssentialsPlugin.getInstance().getTeleport().countdownThenTeleport(p, spawn, "spawn");
    }

    @Override public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) { return PluginBootstrap.super.createPlugin(context); }
}
