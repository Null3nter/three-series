plugins {
    id("io.papermc.paperweight.userdev")
    id("xyz.jpenilla.run-paper")
    id("com.gradleup.shadow")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    implementation("com.zaxxer:HikariCP:6.2.1")
    implementation("org.jetbrains:annotations:26.0.2")
}

tasks {
    shadowJar {
        archiveClassifier.set("")
        archiveBaseName.set("ThreeSeries")

        relocate("com.zaxxer.hikari", "com.yourname.threeseries.libs.hikari")
        relocate("org.slf4j", "com.yourname.threeseries.libs.slf4j")

        minimize {
            exclude(dependency("com.zaxxer:HikariCP:.*"))
        }
    }

    assemble {
        dependsOn(shadowJar)
    }

    runServer {
        minecraftVersion("1.21.11")
    }
}
