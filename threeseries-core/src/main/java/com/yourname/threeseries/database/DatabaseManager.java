package com.yourname.threeseries.database;

import com.yourname.threeseries.ThreeSeries;
import com.yourname.threeseries.config.ConfigManager;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;

/**
 * Manages database connections using HikariCP connection pooling.
 * Supports SQLite (default) and MySQL/MariaDB.
 * Child plugins can request connections from the shared pool.
 */
public class DatabaseManager {

    private final ThreeSeries plugin;
    private final ConfigManager configManager;
    private HikariDataSource dataSource;

    public DatabaseManager(@NotNull ThreeSeries plugin, @NotNull ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    /**
     * Initializes the database connection pool based on configuration.
     */
    public void initialize() {
        HikariConfig config = new HikariConfig();
        String type = configManager.getString("database.type", "sqlite");

        switch (type.toLowerCase()) {
            case "sqlite":
                configureSQLite(config);
                break;
            case "mysql":
            case "mariadb":
                configureMySQL(config);
                break;
            default:
                plugin.getLogger().warning("Unknown database type: " + type + ", falling back to SQLite.");
                configureSQLite(config);
                break;
        }

        // Common pool configuration
        config.setMaximumPoolSize(configManager.getInt("database.connection-pool.max-pool-size", 10));
        config.setMinimumIdle(configManager.getInt("database.connection-pool.min-idle", 2));
        config.setConnectionTimeout(configManager.getLong("database.connection-pool.connection-timeout", 30000));
        config.setIdleTimeout(configManager.getLong("database.connection-pool.idle-timeout", 600000));
        config.setMaxLifetime(configManager.getLong("database.connection-pool.max-lifetime", 1800000));
        config.setPoolName("ThreeSeries-Pool");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

        this.dataSource = new HikariDataSource(config);
        plugin.getLogger().info("Database connection pool created (" + type + ").");
    }

    private void configureSQLite(@NotNull HikariConfig config) {
        String dbFile = configManager.getString("database.sqlite.file", "plugins/ThreeSeries/data.db");
        File file = new File(plugin.getDataFolder(), dbFile.contains("plugins/") ? dbFile.substring(dbFile.lastIndexOf("/plugins/") + 1) : dbFile);
        file.getParentFile().mkdirs();

        config.setJdbcUrl("jdbc:sqlite:" + file.getAbsolutePath());
        config.setDriverClassName("org.sqlite.JDBC");
        config.setMaximumPoolSize(1); // SQLite only supports one connection
        config.addDataSourceProperty("journal_mode", "wal");
        config.addDataSourceProperty("synchronous", "normal");
        config.addDataSourceProperty("busy_timeout", "5000");
    }

    private void configureMySQL(@NotNull HikariConfig config) {
        String host = configManager.getString("database.mysql.host", "localhost");
        int port = configManager.getInt("database.mysql.port", 3306);
        String database = configManager.getString("database.mysql.database", "threeseries");
        String username = configManager.getString("database.mysql.username", "root");
        String password = configManager.getString("database.mysql.password", "");
        boolean useSSL = configManager.getBoolean("database.mysql.use-ssl", false);

        String url = "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=" + useSSL + "&autoReconnect=true&useUnicode=true&characterEncoding=UTF-8";

        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
    }

    /**
     * Gets a connection from the pool.
     * Child plugins should use this method to get database connections.
     *
     * @return A database connection
     * @throws SQLException If a connection cannot be obtained
     */
    @NotNull
    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("DataSource is not initialized or has been closed.");
        }
        return dataSource.getConnection();
    }

    /**
     * Shuts down the connection pool gracefully.
     */
    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            plugin.getLogger().info("Database connection pool closed.");
        }
    }

    /**
     * Checks if the database connection pool is active.
     *
     * @return true if the pool is open and accepting connections
     */
    public boolean isActive() {
        return dataSource != null && !dataSource.isClosed();
    }

    /**
     * Gets the underlying HikariDataSource for advanced use cases.
     * Use with caution - prefer {@link #getConnection()} for standard operations.
     *
     * @return The HikariDataSource
     */
    @NotNull
    public HikariDataSource getDataSource() {
        return dataSource;
    }
}
