package com.yourname.threeseries.api;

import com.yourname.threeseries.config.ConfigManager;
import com.yourname.threeseries.database.DatabaseManager;
import com.yourname.threeseries.gui.GuiManager;
import com.yourname.threeseries.player.PlayerDataExtension;
import com.yourname.threeseries.player.PlayerManager;
import com.yourname.threeseries.player.ThreeSeriesPlayer;
import com.yourname.threeseries.util.Messenger;
import com.yourname.threeseries.util.SoundManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * The public API interface for ThreeSeries.
 * Child plugins should interact with this interface exclusively.
 * <p>
 * Retrieve via:
 * <pre>
 *     ThreeSeriesAPI api = ThreeSeries.getAPI();
 *     // or via ServicesManager:
 *     ThreeSeriesAPI api = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);
 * </pre>
 */
public interface ThreeSeriesAPI {

    @NotNull DatabaseManager getDatabaseManager();

    @NotNull PlayerManager getPlayerManager();

    @Nullable ThreeSeriesPlayer getPlayer(@NotNull UUID uuid);

    @Nullable ThreeSeriesPlayer getPlayer(@NotNull Player player);

    @NotNull Messenger getMessenger();

    void sendMessage(@NotNull Player player, @NotNull String message);

    void broadcastMessage(@NotNull String message);

    @NotNull ConfigManager getConfigManager();

    void reloadConfig();

    /** The shared {@link GuiManager} — register menus via this for central click dispatch. */
    @NotNull GuiManager getGuiManager();

    /** The shared {@link SoundManager} for playing configured sounds. */
    @NotNull SoundManager getSoundManager();

    /**
     * Registers a per-player data extension with the {@link PlayerManager}.
     * The extension's {@link PlayerDataExtension#prepare} is called once to
     * set up any tables, and its load/save methods are invoked during async
     * player load/quit.
     */
    void registerPlayerDataExtension(@NotNull PlayerDataExtension extension);
}