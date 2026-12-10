package com.yourname.threeseries.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;
import org.jetbrains.annotations.NotNull;

import java.net.URL;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

/** Fluent builder for {@link ItemStack} with MiniMessage support. */
public class ItemBuilder {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final ItemStack item;

    public ItemBuilder(@NotNull Material material) {
        this.item = new ItemStack(material);
    }

    public ItemBuilder name(@NotNull String miniMessage) {
        ItemMeta m = item.getItemMeta();
        m.displayName(MM.deserialize(miniMessage));
        item.setItemMeta(m);
        return this;
    }

    public ItemBuilder lore(@NotNull String... lines) {
        ItemMeta m = item.getItemMeta();
        List<Component> lore = new ArrayList<>(lines.length);
        for (String l : lines) lore.add(MM.deserialize(l));
        m.lore(lore);
        item.setItemMeta(m);
        return this;
    }

    public ItemBuilder amount(int amount) { item.setAmount(amount); return this; }
    public @NotNull ItemStack build() { return item; }

    /** Creates a player head item with the given player's skin. */
    @NotNull
    public static ItemStack playerHead(@NotNull Player owner, @NotNull String name, @NotNull String... lore) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        meta.setOwningPlayer(owner);
        meta.displayName(MM.deserialize(name));
        List<Component> loreC = new ArrayList<>(lore.length);
        for (String l : lore) loreC.add(MM.deserialize(l));
        meta.lore(loreC);
        head.setItemMeta(meta);
        return head;
    }

    /**
     * Creates a player head with a custom base64-encoded texture.
     * The base64 is decoded as the standard Minecraft textures JSON
     * ({@code {"textures":{"SKIN":{"url":"..."}}}}). Falls back silently on parse failure.
     */
    @NotNull
    public static ItemStack headTexture(@NotNull String base64, @NotNull String name, @NotNull String... lore) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        try {
            PlayerProfile profile = Bukkit.createPlayerProfile(UUID.randomUUID());
            String decoded = new String(Base64.getDecoder().decode(base64));
            int urlIdx = decoded.indexOf("\"url\":\"");
            if (urlIdx >= 0) {
                int start = urlIdx + 7;
                int end = decoded.indexOf('"', start);
                String url = decoded.substring(start, end).replace("\\u003d", "=").replace("\\u0026", "&");
                profile.getTextures().setSkin(new URL(url));
                meta.setOwnerProfile(profile);
            }
        } catch (Exception ignored) {}
        meta.displayName(MM.deserialize(name));
        List<Component> loreC = new ArrayList<>(lore.length);
        for (String l : lore) loreC.add(MM.deserialize(l));
        meta.lore(loreC);
        head.setItemMeta(meta);
        return head;
    }
}
