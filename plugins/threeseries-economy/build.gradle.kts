plugins { id("com.gradleup.shadow") }
repositories { maven("https://jitpack.io") }
dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly(project(":threeseries-core"))
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
}
tasks {
    shadowJar { archiveClassifier.set(""); archiveBaseName.set("ThreeSeries-Economy") }
    assemble { dependsOn(shadowJar) }
}
