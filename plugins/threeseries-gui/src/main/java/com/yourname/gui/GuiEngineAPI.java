package com.yourname.gui;

import com.yourname.threeseries.gui.Menu;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

/**
 * Public API exposed via Bukkit's {@code ServicesManager}.
 * Other child plugins register named menus with {@link #register},
 * then open them for players with {@link #open(Player, String)}.
 */
public interface GuiEngineAPI {

    /**
     * Registers a named menu factory. The factory receives the player
     * it will be opened for and should return a ready-to-open {@link Menu}.
     */
    void register(@NotNull String id, @NotNull Function<Player, Menu> factory);

    /** Removes a previously registered menu factory. */
    void unregister(@NotNull String id);

    /** Opens a registered menu for the given player. Returns false if the id is unknown. */
    boolean open(@NotNull Player player, @NotNull String id);

    /** Returns true if a menu with the given id is registered. */
    boolean isRegistered(@NotNull String id);

    /** Returns the registered factory for the id, or null. */
    @Nullable Function<Player, Menu> getFactory(@NotNull String id);
}
