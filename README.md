# 3 Series - Modular Minecraft Paper Plugin Ecosystem

A foundational core plugin and API library for building modular Minecraft Paper plugins. **ThreeSeries** loads first on your server and provides shared utilities, database connections, player data caching, and messaging tools to all dependent (child) plugins.

## Project Structure

```
three-series/
├── settings.gradle.kts              # Multi-module Gradle settings
├── build.gradle.kts                 # Root build configuration
├── gradle.properties                # Gradle JVM properties
├── threeseries-core/                # Core API plugin (main JAR)
│   ├── build.gradle.kts
│   └── src/main/
│       ├── java/com/yourname/threeseries/
│       │   ├── ThreeSeries.java           # Main plugin class
│       │   ├── ThreeSeriesBootstrap.java  # Bootstrap lifecycle handler
│       │   ├── ThreeSeriesLoader.java     # Plugin classpath loader
│       │   ├── api/
│       │   │   ├── ThreeSeriesAPI.java           # Public API interface
│       │   │   └── impl/ThreeSeriesAPIImpl.java  # API implementation
│       │   ├── player/
│       │   │   ├── ThreeSeriesPlayer.java  # Cached player profile
│       │   │   └── PlayerManager.java      # Async player data manager
│       │   ├── database/
│       │   │   └── DatabaseManager.java    # HikariCP connection pool
│       │   ├── config/
│       │   │   └── ConfigManager.java      # YAML config handler
│       │   └── util/
│       │       └── Messenger.java          # MiniMessage wrapper
│       └── resources/
│           ├── paper-plugin.yml
│           └── config.yml
└── threeseries-example-module/      # Example child plugin
    ├── build.gradle.kts
    └── src/main/
        ├── java/com/yourname/examplemodule/
        │   ├── ExampleModule.java
        │   └── ExampleModuleBootstrap.java
        └── resources/
            └── paper-plugin.yml
```

## Requirements

- **Minecraft:** Paper 1.21.11+ (compatible with all 1.21.x and newer)
- **Java:** JDK 25 toolchain (targets Java 21 bytecode for compatibility)
- **Build System:** Gradle 8.12+

## Building

### Build all modules:
```bash
./gradlew build
```

### Build only the core plugin:
```bash
./gradlew :threeseries-core:build
```

### Build only the example module:
```bash
./gradlew :threeseries-example-module:build
```

### Shadow JARs (production-ready):
```bash
./gradlew shadowJar
```

### Run a local Paper test server:
```bash
./gradlew :threeseries-core:runServer
```

## Installation

1. Build the project using `./gradlew shadowJar`
2. Copy `threeseries-core/build/libs/ThreeSeries-*.jar` to your server's `/plugins` folder
3. Copy `threeseries-example-module/build/libs/ExampleModule-*.jar` to `/plugins` (optional, for testing)
4. Start the server - ThreeSeries will load first and initialize the database
5. Configure `plugins/ThreeSeries/config.yml` as needed

## Using ThreeSeries in Your Plugin

### 1. Add the dependency in your `build.gradle.kts`:
```kotlin
dependencies {
    compileOnly(project(":threeseries-core"))
    // or if using a published JAR:
    // compileOnly(files("libs/ThreeSeries-1.0.0.jar"))
}
```

### 2. Configure `paper-plugin.yml`:
```yaml
dependencies:
  server:
    ThreeSeries:
      load: BEFORE
      required: true
      join-classpath: true
```

### 3. Access the API in your code:
```java
// Via static accessor
ThreeSeriesAPI api = ThreeSeries.getAPI();

// Via ServicesManager (recommended)
ThreeSeriesAPI api = Bukkit.getServicesManager().load(ThreeSeriesAPI.class);

// Send a formatted message
api.sendMessage(player, "<green>Hello from your child plugin!");

// Get a player's cached profile
ThreeSeriesPlayer profile = api.getPlayer(player);
```

## Features

### Messaging Utility
- Wraps Kyori Adventure's `MiniMessage` with configurable prefix
- Helper methods: `send(Player, String)`, `broadcast(String)`, `sendActionBar(Player, String)`
- Legacy serialization support for logging

### Player Data Caching
- `ThreeSeriesPlayer` objects with async load/unload on join/quit
- Automatic database persistence via HikariCP
- Child plugins can store custom data via `serializedData` field

### Database Manager
- HikariCP connection pooling
- SQLite by default, MySQL/MariaDB support
- Shared connection pool accessible by all child plugins

### Configuration Manager
- Clean YAML configuration handler
- Default saving and reload support

## API Reference

See `ThreeSeriesAPI.java` for the complete API interface documentation.

## License

This project is provided as-is for use in Minecraft server development.
