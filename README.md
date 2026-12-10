# 3 Series - Modular Minecraft Paper Plugin Ecosystem

A foundational core plugin and API library for building modular Minecraft Paper plugins. **ThreeSeries** loads first on your server and provides shared utilities, database connections, player data caching, and messaging tools to all dependent (child) plugins.

## Project Structure

```
three-series/
├── pom.xml                            # Maven multi-module parent
├── settings.gradle.kts                # Gradle multi-module settings (alternative)
├── build.gradle.kts                   # Gradle root config (alternative)
├── threeseries-core/                  # Core API plugin (main JAR)
│   ├── pom.xml                        # Maven build for core
│   ├── build.gradle.kts               # Gradle build for core (alternative)
│   └── src/main/
│       ├── java/com/yourname/threeseries/
│       │   ├── ThreeSeries.java
│       │   ├── ThreeSeriesBootstrap.java
│       │   ├── ThreeSeriesLoader.java
│       │   ├── api/
│       │   │   ├── ThreeSeriesAPI.java
│       │   │   └── impl/ThreeSeriesAPIImpl.java
│       │   ├── player/
│       │   │   ├── ThreeSeriesPlayer.java
│       │   │   └── PlayerManager.java
│       │   ├── database/
│       │   │   └── DatabaseManager.java
│       │   ├── config/
│       │   │   └── ConfigManager.java
│       │   └── util/
│       │       └── Messenger.java
│       └── resources/
│           ├── paper-plugin.yml
│           └── config.yml
└── threeseries-example-module/        # Example child plugin
    ├── pom.xml                        # Maven build for example module
    ├── build.gradle.kts               # Gradle build for example module (alternative)
    └── src/main/
        ├── java/com/yourname/examplemodule/
        │   ├── ExampleModule.java
        │   └── ExampleModuleBootstrap.java
        └── resources/
            └── paper-plugin.yml
```

## Requirements

- **Minecraft:** Paper 1.21.11+ (compatible with all 1.21.x and newer)
- **Java:** JDK 21+ (Maven compiles with Java 21 target)
- **Build System:** Maven 3.9+ (or Gradle 8.12+)

## Building

Both Maven and Gradle builds are supported. Use whichever you prefer.

### With Maven

#### Build all modules:
```bash
mvn clean package
```

#### Build only the core plugin:
```bash
mvn clean package -pl threeseries-core -am
```

#### Build only the example module:
```bash
mvn clean package -pl threeseries-example-module -am
```

#### Skip tests:
```bash
mvn clean package -DskipTests
```

#### Install to local repository (useful for local development):
```bash
mvn clean install
```

### With Gradle (alternative)

```bash
./gradlew build
./gradlew shadowJar
./gradlew :threeseries-core:runServer
```

## Installation

1. Build the project using `mvn clean package`
2. Copy `threeseries-core/target/ThreeSeries-1.0.0-SNAPSHOT.jar` to your server's `/plugins` folder
3. Copy `threeseries-example-module/target/ExampleModule-1.0.0-SNAPSHOT.jar` to `/plugins` (optional, for testing)
4. Start the server - ThreeSeries will load first and initialize the database
5. Configure `plugins/ThreeSeries/config.yml` as needed

## Output JARs

| Module | Maven Output | Gradle Output |
|--------|-------------|---------------|
| Core Plugin | `threeseries-core/target/ThreeSeries-1.0.0-SNAPSHOT.jar` | `threeseries-core/build/libs/ThreeSeries-*.jar` |
| Example Module | `threeseries-example-module/target/ExampleModule-1.0.0-SNAPSHOT.jar` | `threeseries-example-module/build/libs/ExampleModule-*.jar` |

## Using ThreeSeries in Your Plugin

### 1. Maven dependency in your `pom.xml`:
```xml
<dependency>
    <groupId>com.yourname.threeseries</groupId>
    <artifactId>threeseries-core</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>
```

### 2. Gradle dependency (alternative):
```kotlin
dependencies {
    compileOnly(project(":threeseries-core"))
    // or if using a published JAR:
    // compileOnly(files("libs/ThreeSeries-1.0.0.jar"))
}
```

### 3. Configure `paper-plugin.yml`:
```yaml
dependencies:
  server:
    ThreeSeries:
      load: BEFORE
      required: true
      join-classpath: true
```

### 4. Access the API in your code:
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