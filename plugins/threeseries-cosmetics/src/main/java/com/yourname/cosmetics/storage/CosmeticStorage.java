package com.yourname.cosmetics.storage;

import com.yourname.cosmetics.api.CosmeticType;
import com.yourname.threeseries.database.DatabaseManager;
import java.sql.*;
import java.util.*;

public class CosmeticStorage {
    private final DatabaseManager db;

    public CosmeticStorage(DatabaseManager db) {
        this.db = db;
        createTables();
    }

    private void createTables() {
        try (Connection conn = db.getConnection()) {
            conn.prepareStatement(
                "CREATE TABLE IF NOT EXISTS cosmetic_unlocks (" +
                "player_uuid VARCHAR(36) NOT NULL, " +
                "cosmetic_id VARCHAR(64) NOT NULL, " +
                "unlocked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "PRIMARY KEY (player_uuid, cosmetic_id))"
            ).executeUpdate();

            conn.prepareStatement(
                "CREATE TABLE IF NOT EXISTS cosmetic_equipped (" +
                "player_uuid VARCHAR(36) NOT NULL, " +
                "cosmetic_type VARCHAR(32) NOT NULL, " +
                "cosmetic_id VARCHAR(64), " +
                "PRIMARY KEY (player_uuid, cosmetic_type))"
            ).executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean unlock(UUID playerId, String cosmeticId) {
        try (Connection conn = db.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "INSERT OR IGNORE INTO cosmetic_unlocks (player_uuid, cosmetic_id) VALUES (?, ?)"
            );
            stmt.setString(1, playerId.toString());
            stmt.setString(2, cosmeticId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean isUnlocked(UUID playerId, String cosmeticId) {
        try (Connection conn = db.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT 1 FROM cosmetic_unlocks WHERE player_uuid = ? AND cosmetic_id = ?"
            );
            stmt.setString(1, playerId.toString());
            stmt.setString(2, cosmeticId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void saveEquipped(UUID playerId, CosmeticType type, String cosmeticId) {
        try (Connection conn = db.getConnection()) {
            PreparedStatement stmt;
            if (cosmeticId == null) {
                stmt = conn.prepareStatement(
                    "DELETE FROM cosmetic_equipped WHERE player_uuid = ? AND cosmetic_type = ?"
                );
                stmt.setString(1, playerId.toString());
                stmt.setString(2, type.name());
            } else {
                stmt = conn.prepareStatement(
                    "INSERT OR REPLACE INTO cosmetic_equipped (player_uuid, cosmetic_type, cosmetic_id) VALUES (?, ?, ?)"
                );
                stmt.setString(1, playerId.toString());
                stmt.setString(2, type.name());
                stmt.setString(3, cosmeticId);
            }
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Map<CosmeticType, String> loadEquipped(UUID playerId) {
        Map<CosmeticType, String> equipped = new HashMap<>();
        try (Connection conn = db.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "SELECT cosmetic_type, cosmetic_id FROM cosmetic_equipped WHERE player_uuid = ?"
            );
            stmt.setString(1, playerId.toString());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                CosmeticType type = CosmeticType.valueOf(rs.getString("cosmetic_type"));
                String cosmeticId = rs.getString("cosmetic_id");
                equipped.put(type, cosmeticId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return equipped;
    }
}
