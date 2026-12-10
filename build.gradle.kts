plugins {
    java
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.17" apply false
    id("xyz.jpenilla.run-paper") version "2.3.1" apply false
    id("com.gradleup.shadow") version "8.3.6" apply false
}

subprojects {
    apply(plugin = "java")

    group = "com.yourname.threeseries"

    // Each subproject can override its own version in its build.gradle.kts
    if (version == "unspecified" || version.toString().isEmpty()) {
        version = "1.0.0-SNAPSHOT"
    }

    java {
        toolchain.languageVersion.set(JavaLanguageVersion.of(25))
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    repositories {
        mavenCentral()
        maven("https://repo.papermc.io/repository/maven-public/")
        maven("https://repo.aikar.co/content/groups/aikar/")
        maven("https://libraries.minecraft.net")
    }

    dependencies {
        compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release.set(21)
        options.compilerArgs.add("-parameters")
    }

    tasks.withType<Javadoc> {
        options.encoding = "UTF-8"
    }
}
