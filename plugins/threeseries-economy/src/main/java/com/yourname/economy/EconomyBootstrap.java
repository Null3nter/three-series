package com.yourname.economy;

import com.mojang.brigadier.arguments.DoubleArgumentType;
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

import java.util.List;

public class EconomyBootstrap implements PluginBootstrap {
    @Override
    public void bootstrap(@NotNull BootstrapContext context) {
        LifecycleEventManager<BootstrapContext> manager = context.getLifecycleManager();
        manager.registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();

            // /balance [target]
            commands.register(Commands.literal("balance")
                    .executes(ctx -> {
                        if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                        double bal = EconomyPlugin.getInstance().getEconomy().getBalance(p.getUniqueId());
                        p.sendMessage(MiniMessage.miniMessage().deserialize("<gray>Balance: <gold>" + String.format("%.2f", bal)));
                        return 1;
                    })
                    .then(Commands.argument("target", ArgumentTypes.players())
                            .requires(s -> s.getSender().hasPermission("threeseries.balance.others"))
                            .executes(ctx -> {
                                var r = ctx.getArgument("target", PlayerSelectorArgumentResolver.class);
                                for (Player t : r.resolve(ctx.getSource())) {
                                    double bal = EconomyPlugin.getInstance().getEconomy().getBalance(t.getUniqueId());
                                    ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize(
                                            "<gray>" + t.getName() + "'s balance: <gold>" + String.format("%.2f", bal)));
                                }
                                return 1;
                            }))
                    .build(), "Check balance", List.of("bal", "money"));

            // /pay <target> <amount>
            commands.register(Commands.literal("pay")
                    .then(Commands.argument("target", ArgumentTypes.players())
                            .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0.01))
                                    .executes(ctx -> {
                                        if (!(ctx.getSource().getSender() instanceof Player p)) return 0;
                                        var r = ctx.getArgument("target", PlayerSelectorArgumentResolver.class);
                                        double amount = ctx.getArgument("amount", Double.class);
                                        var eco = EconomyPlugin.getInstance().getEconomy();
                                        for (Player t : r.resolve(ctx.getSource())) {
                                            if (t.getUniqueId().equals(p.getUniqueId())) continue;
                                            if (!eco.withdraw(p.getUniqueId(), amount)) {
                                                p.sendMessage(MiniMessage.miniMessage().deserialize("<red>Insufficient funds."));
                                                return 0;
                                            }
                                            eco.deposit(t.getUniqueId(), amount);
                                            p.sendMessage(MiniMessage.miniMessage().deserialize("<green>Paid <gold>" + amount + "<green> to <white>" + t.getName()));
                                            t.sendMessage(MiniMessage.miniMessage().deserialize("<green>Received <gold>" + amount + "<green> from <white>" + p.getName()));
                                        }
                                        return 1;
                                    })))
                    .build(), "Pay a player", List.of());

            // /eco set <target> <amount>
            commands.register(Commands.literal("eco")
                    .requires(s -> s.getSender().hasPermission("threeseries.eco.admin"))
                    .then(Commands.literal("set")
                            .then(Commands.argument("target", ArgumentTypes.players())
                                    .then(Commands.argument("amount", DoubleArgumentType.doubleArg(0))
                                            .executes(ctx -> {
                                                var r = ctx.getArgument("target", PlayerSelectorArgumentResolver.class);
                                                double amt = ctx.getArgument("amount", Double.class);
                                                for (Player t : r.resolve(ctx.getSource())) {
                                                    EconomyPlugin.getInstance().getEconomy().setBalance(t.getUniqueId(), amt);
                                                    t.sendMessage(MiniMessage.miniMessage().deserialize("<green>Balance set to <gold>" + amt));
                                                }
                                                ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize("<green>Done."));
                                                return 1;
                                            }))))
                    .build(), "Admin economy commands", List.of());
        });
    }

    @Override public @NotNull JavaPlugin createPlugin(@NotNull PluginProviderContext context) { return PluginBootstrap.super.createPlugin(context); }
}
