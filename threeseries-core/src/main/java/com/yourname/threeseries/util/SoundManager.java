package com.yourname.threeseries.util;

import com.yourname.threeseries.ThreeSeries;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Utility for playing sounds to players using the core's configuration.
 * Sounds can be configured per-key in config.yml under 'sounds.*'.
 */
public class SoundManager {

    private final ThreeSeries plugin;

    public SoundManager(@NotNull ThreeSeries plugin) {
        this.plugin = plugin;
    }

    /** Play a sound at the player's location with default volume (1.0) and pitch (1.0). */
    public void play(@NotNull Player player, @NotNull Sound sound) {
        play(player, sound, 1.0f, 1.0f);
    }

    public void play(@NotNull Player player, @NotNull Sound sound, float volume, float pitch) {
        player.playSound(player.getLocation(), sound, volume, pitch);
    }

    /**
     * Plays a sound configured at {@code sounds.<configKey>.type / volume / pitch}.
     * If the key is missing or invalid, nothing is played.
     */
    public void play(@NotNull Player player, @NotNull String configKey) {
        String type = plugin.getConfigManager().getString("sounds." + configKey + ".type");
        if (type == null) return;
        try {
            Sound sound = Sound.valueOf(type.toUpperCase());
            float volume = (float) plugin.getConfigManager().getDouble("sounds." + configKey + ".volume", 1.0);
            float pitch = (float) plugin.getConfigManager().getDouble("sounds." + configKey + ".pitch", 1.0);
            play(player, sound, volume, pitch);
        } catch (IllegalArgumentException ignored) {
            plugin.getLogger().warning("Unknown sound in config 'sounds." + configKey + ".type': " + type);
        }
    }
}
