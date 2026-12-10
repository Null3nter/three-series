# Three Series — Modular Minecraft Plugin Ecosystem

A central library/API core plugin plus a modular suite of child plugins for Paper servers. Everything shares the same HikariCP connection pool, async player cache, MiniMessage utility, GUI engine, and sound manager.

## Ecosystem at a Glance

| # | Plugin | Purpose | Depends on |
|---|---|---|---|
| ★ | **ThreeSeries (core)** | Database pool, player cache, MiniMessage, GUI builder API, sound manager, config handler | — |
| 1 | **3Series-Discord** | JDA bot: chat mirror, /link, status embed, console relay, mod-log embeds | Core |
| 2 | **3Series-Punishments** | Ban, mute, warn, kick suite with Discord audit + DMs | Core, Discord (soft) |
| 3 | **3Series-Economy** | Shared currency + Vault bridge + Discord `/balance` | Core, Discord (soft) |
| 4 | **3Series-Essentials** | Homes, warps, spawn, TPA with countdown/cooldown | Core |
| 5 | **3Series-Chat** | Rank prefixes, hover cards, local/global channels, @mentions | Core, Discord/Economy (soft) |
| 6 | **3Series-GUI** | Menu engine — named registry + runtime open-by-id | Core |
| 7 | **3Series-Menu** | `/menu` hub with live player profile head | Core, GUI |

## Repository Structure

```
three-series/
├── pom.xml                              # Parent POM (shared config + dependency mgmt)
├── build.gradle.kts                     # Root Gradle build
├── settings.gradle.kts                  # Gradle module includes
│
├── threeseries-core/                     # ★ Core API Plugin
│   ├── pom.xml / build.gradle.kts
│   └── src/main/
│       ├── java/com/yourname/threeseries/
│       │   ├── ThreeSeries.java
│       │   ├── api/{ThreeSeriesAPI, impl/ThreeSeriesAPIImpl}
│       │   ├── config/ConfigManager
│       │   ├── database/DatabaseManager
│       │   ├── player/{ThreeSeriesPlayer, PlayerManager, PlayerDataExtension}
│       │   ├── gui/{Menu, PaginatedMenu, ConfirmMenu, ItemBuilder, GuiManager}
│       │   └── util/{Messenger, SoundManager}
│       └── resources/{paper-plugin.yml, config.yml}
│
└── plugins/                             # ★ Child Plugins
    ├── pom.xml                          #   Aggregator POM
    ├── threeseries-example-module/      #   Reference demo
    ├── threeseries-gui/                 #   Menu engine
    ├── threeseries-menu/                #   /menu hub
    ├── threeseries-chat/                #   Chat formatting
    ├── threeseries-essentials/          #   Homes, warps, TPA
    ├── threeseries-economy/             #   Currency + Vault
    ├── threeseries-punishments/         #   Moderation suite
    └── threeseries-discord/             #   Discord bridge (shades JDA)
```

Each child plugin has its own `<version>`, its own pom.xml, and can be built or updated independently.

## Build Commands

### Maven

```bash
# Build everything (core + all plugins)
mvn clean package

# Build ONLY the core
mvn clean package -pl threeseries-core

# Build ONE specific plugin (with its dependencies)
mvn clean package -pl plugins/threeseries-discord -am

# Install everything to the local Maven repo
mvn clean install

# Standalone build (from a plugin directory) — requires core installed first
cd plugins/threeseries-discord
mvn clean package
```

### Gradle

```bash
./gradlew shadowJar
./gradlew :threeseries-core:shadowJar
./gradlew :plugins:threeseries-discord:shadowJar
./gradlew :threeseries-core:runServer
```

## Output JARs

| Plugin | Path |
|---|---|
| Core | `threeseries-core/target/ThreeSeries-*.jar` |
| Discord | `plugins/threeseries-discord/target/ThreeSeries-Discord-*.jar` |
| Punishments | `plugins/threeseries-punishments/target/ThreeSeries-Punishments-*.jar` |
| Economy | `plugins/threeseries-economy/target/ThreeSeries-Economy-*.jar` |
| Essentials | `plugins/threeseries-essentials/target/ThreeSeries-Essentials-*.jar` |
| Chat | `plugins/threeseries-chat/target/ThreeSeries-Chat-*.jar` |
| GUI | `plugins/threeseries-gui/target/ThreeSeries-GUI-*.jar` |
| Menu | `plugins/threeseries-menu/target/ThreeSeries-Menu-*.jar` |

Drop them into your server's `/plugins` folder.

## Configuration Quick-Starts

### Discord
Edit `plugins/ThreeSeries-Discord/config.yml`:
```yaml
discord:
  token: "PUT_YOUR_BOT_TOKEN_HERE"
  guild-id: 123456789
  chat-channel: 123
  mod-logs-channel: 456
  console-channel: 789
```

### Economy
Edit `plugins/ThreeSeries-Economy/config.yml`:
```yaml
economy:
  starting-balance: 100.0
  currency-singular: coin
  currency-plural: coins
```

### Essentials
Edit `plugins/ThreeSeries-Essentials/config.yml`:
```yaml
essentials:
  teleport:
    countdown-seconds: 3
    cooldown-seconds: 60
  homes:
    max: 5
    vip-max: 10
```

## Adding Your Own Child Plugin

1. Create `plugins/my-new-plugin/`
2. Copy the POM template below
3. Add `<module>my-new-plugin</module>` to `plugins/pom.xml`
4. Add `include("plugins:my-new-plugin")` to `settings.gradle.kts`
5. Build!

<details><summary>POM template</summary>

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
    <version>1.0.0-SNAPSHOT</version>
    <name>My New Plugin</name>
    <dependencies>
        <dependency><groupId>io.papermc.paper</groupId><artifactId>paper-api</artifactId></dependency>
        <dependency><groupId>com.yourname.threeseries</groupId><artifactId>threeseries-core</artifactId></dependency>
    </dependencies>
    <build><finalName>MyNewPlugin-${project.version}</finalName></build>
</project>
```
</details>

## Technical Details

- **Target Platform:** Paper API 1.21.11+ (`api-version: '1.21'`)
- **Java:** Toolchain 25 → bytecode target 21 (`--release 21`)
- **Core features:** HikariCP (SQLite/MySQL), MiniMessage, async player cache, extensible per-player metadata via `PlayerDataExtension`, GUI builder API, sound manager
- **Child plugins** depend on core via `provided` scope — core JAR must be in `/plugins` at runtime

## Using the Core API in Your Plugin

```java
ThreeSeriesAPI api = ThreeSeries.getAPI();
// or: Bukkit.getServicesManager().load(ThreeSeriesAPI.class);

// Send formatted messages
api.sendMessage(player, "<green>Hello!");

// Read/write player data
ThreeSeriesPlayer p = api.getPlayer(player);
p.setMeta("my.key", someValue);

// Persist per-player data with a PlayerDataExtension
api.registerPlayerDataExtension(new PlayerDataExtension() { /* ... */ });

// Open GUIs
api.getGuiManager().open(player, myMenu);

// Play sounds
api.getSoundManager().play(player, "teleport");
```

## License

All rights reserved. Modify and use as you wish for your own server.