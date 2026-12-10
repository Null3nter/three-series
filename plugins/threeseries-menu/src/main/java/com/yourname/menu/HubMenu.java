package com.yourname.menu;

import com.yourname.threeseries.api.ThreeSeriesAPI;
import com.yourname.threeseries.gui.ItemBuilder;
import com.yourname.threeseries.gui.Menu;
import com.yourname.threeseries.player.ThreeSeriesPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.Instant;
import java.util.function.Function;

/**
 * The /menu hub: a 3-row menu with the player's live profile head at slot 4,
 * then shortcut buttons for any registered 'hub' menus (warps, homes, etc.).
 */
public class HubMenu extends Menu {

    public HubMenu(@NotNull Player player) { super(player); }

    @Override public @NotNull Component title() {
        return MiniMessage.miniMessage().deserialize("<gradient:#8b5cf6:#6366f1>3 Series Hub</gradient>");
    }

    @Override public int size() { return 27; }

    @Override
    public void setup() {
        for (int i = 0; i < 27; i++) {
            inventory.setItem(i, new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).name(" ").build());
        }

        ThreeSeriesAPI api = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
        ThreeSeriesPlayer profile = api != null ? api.getPlayer(player) : null;
        String playtime = profile != null ? formatMillis(profile.getPlayTimeMillis()) : "unknown";
        String firstJoin = profile != null ? Instant.ofEpochMilli(profile.getFirstJoinTime()).toString().substring(0, 10) : "never";

        inventory.setItem(4, ItemBuilder.playerHead(player,
                "<yellow><bold>" + player.getName(),
                "<gray>First join: <white>" + firstJoin,
                "<gray>Playtime: <white>" + playtime,
                "",
                "<gray>Balance: <gold>" + formatBalance(api, profile),
                "<gray>Discord: <blue>" + discordTag(profile)));

        // Shortcut buttons (clicking opens the named GUI engine menu)
        inventory.setItem(11, new ItemBuilder(Material.ENDER_PEARL)
                .name("<aqua><bold>Homes & Warps")
                .lore("<gray>Open the teleport menu").build());
        inventory.setItem(13, new ItemBuilder(Material.BOOK)
                .name("<green><bold>Server Info")
                .lore("<gray>Rules, staff, links").build());
        inventory.setItem(15, new ItemBuilder(Material.PLAYER_HEAD)
                .name("<red><bold>Profile")
                .lore("<gray>Chat, mentions, settings").build());
    }

    @Override
    public void handleClick(@NotNull InventoryClickEvent event) {
        int slot = event.getRawSlot();
        if (slot == 11) openEngineMenu("teleport");
        else if (slot == 13) openEngineMenu("info");
        else if (slot == 15) openEngineMenu("profile");
    }

    private void openEngineMenu(String id) {
        try {
            Class<?> apiClass = Class.forName("com.yourname.gui.GuiEngineAPI");
            RegisteredServiceProvider<?> rsp = Bukkit.getServicesManager().getRegistration(apiClass);
            if (rsp == null) {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<red>3Series-GUI engine not loaded."));
                return;
            }
            Object guiApi = rsp.getProvider();
            Boolean opened = (Boolean) apiClass.getMethod("open", Player.class, String.class).invoke(guiApi, player, id);
            if (!opened) {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Menu '" + id + "' is not registered yet."));
            }
        } catch (Exception e) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<red>3Series-GUI engine not available."));
        }
    }

    private static String formatMillis(long ms) {
        if (ms <= 0) return "0m";
        Duration d = Duration.ofMillis(ms);
        long h = d.toHours(), m = d.toMinutesPart();
        return h > 0 ? h + "h " + m + "m" : m + "m";
    }

    private static String formatBalance(ThreeSeriesAPI api, ThreeSeriesPlayer p) {
        if (api == null || p == null) return "-";
        Double bal = p.getMeta("economy.balance");
        return bal != null ? String.format("%.2f", bal) : "-";
    }

    private static String discordTag(ThreeSeriesPlayer p) {
        if (p == null) return "not linked";
        String tag = p.getMeta("discord.tag");
        return tag != null ? tag : "not linked";
    }
}
