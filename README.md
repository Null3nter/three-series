# Three Series — Modular Minecraft Plugin Ecosystem

A central library/API core plugin for Paper servers that provides shared utilities, database connections, player data caching, and messaging tools to all dependent child plugins.

## Repository Structure

```
three-series/
├── pom.xml                              # Parent POM (shared config, dependency management)
├── build.gradle.kts                     # Root Gradle build
├── settings.gradle.kts                  # Gradle module includes
├── gradle.properties
│
├── threeseries-core/                    # ★ Core API Plugin
│   ├── pom.xml                          #   Version: 1.0.0-SNAPSHOT
│   ├── build.gradle.kts
│   └── src/main/
│       ├── java/com/yourname/threeseries/
│       │   ├── ThreeSeries.java                 # Main plugin class
│       │   ├── ThreeSeriesBootstrap.java         # Bootstrap lifecycle
│       │   ├── ThreeSeriesLoader.java            # Classpath loader
│       │   ├── api/
│       │   │   ├── ThreeSeriesAPI.java           # Public API interface
│       │   │   └── impl/ThreeSeriesAPIImpl.java  # API implementation
│       │   ├── config/ConfigManager.java         # YAML config handler
│       │   ├── database/DatabaseManager.java     # HikariCP connection pool
│       │   ├── player/
│       │   │   ├── ThreeSeriesPlayer.java        # Cached player profile
│       │   │   └── PlayerManager.java            # Async player data manager
│       │   └── util/Messenger.java               # MiniMessage wrapper
│       └── resources/
│           ├── paper-plugin.yml
│           └── config.yml
│
└── plugins/                             # ★ Child Plugins Directory
    ├── pom.xml                          #   Aggregator POM (lists all child modules)
    │
    └── threeseries-example-module/      #   Example Child Plugin
        ├── pom.xml                      #   Version: 1.0.0-SNAPSHOT (independent!)
        ├── build.gradle.kts
        └── src/main/
            ├── java/com/yourname/examplemodule/
            │   ├── ExampleModule.java            # Main plugin class
            │   └── ExampleModuleBootstrap.java   # Brigadier /hello command
            └── resources/
                └── paper-plugin.yml
```

## Adding a New Child Plugin

1. **Create the folder:** `plugins/my-new-plugin/`
2. **Add `pom.xml`** with its own `<version>` (see template below)
3. **Register it** in `plugins/pom.xml` under `<modules>`
4. **Register it** in `settings.gradle.kts` via `include("plugins:my-new-plugin")`
5. **Build it!**

### Child Plugin POM Template

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.yourname.threeseries</groupId>
        <artifactId>three-series-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
        <relativePath>../../pom.xml</relativePath>
    </parent>

    <artifactId>my-new-plugin</artifactId>
    <version>1.0.0-SNAPSHOT</version>  <!-- YOUR OWN VERSION -->
    <name>My New Plugin</name>

    <dependencies>
        <dependency>
            <groupId>io.papermc.paper</groupId>
            <artifactId>paper-api</artifactId>
        </dependency>
        <dependency>
            <groupId>com.yourname.threeseries</groupId>
            <artifactId>threeseries-core</artifactId>
        </dependency>
    </dependencies>

    <build>
        <finalName>MyNewPlugin-${project.version}</finalName>
    </build>
</project>
```

## Build Commands

### Maven

```bash
# Build everything (core + all plugins)
mvn clean package

# Build ONLY the core
mvn clean package -pl threeseries-core

# Build ONE specific plugin (with dependencies)
mvn clean package -pl plugins/threeseries-example-module -am

# Install everything to local Maven repo
mvn clean install

# Build a plugin standalone (from its own directory)
# NOTE: Requires core to be installed first (mvn install on core)
cd plugins/threeseries-example-module
mvn clean package
```

### Gradle

```bash
# Build everything
./gradlew shadowJar

# Build only the core
./gradlew :threeseries-core:shadowJar

# Build only one plugin
./gradlew :plugins:threeseries-example-module:shadowJar

# Run a local Paper test server
./gradlew :threeseries-core:runServer
```

## Output JARs

| Module | Maven Output | Gradle Output |
|--------|-------------|---------------|
| Core | `threeseries-core/target/ThreeSeries-*.jar` | `threeseries-core/build/libs/ThreeSeries-*.jar` |
| Example | `plugins/threeseries-example-module/target/ExampleModule-*.jar` | `plugins/threeseries-example-module/build/libs/ExampleModule-*.jar` |

## Technical Details

- **Target Platform:** Paper API 1.21.11+ (`api-version: '1.21'`)
- **Java:** Toolchain 25 → bytecode target 21 (`--release 21`)
- **Core features:** HikariCP (SQLite/MySQL), MiniMessage, async player cache, YAML config
- **Child plugins** depend on core via `provided` scope — core JAR must be in `/plugins` at runtime

## Using the Core in External Projects

After `mvn install`, any project can depend on the core:

```xml
<dependency>
    <groupId>com.yourname.threeseries</groupId>
    <artifactId>threeseries-core</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <scope>provided</scope>
</dependency>
```
