plugins { id("com.gradleup.shadow") }
dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly(project(":threeseries-core"))
    compileOnly(project(":plugins:threeseries-gui"))
    compileOnly("com.comphenix.protocol:ProtocolLib:5.1.0")
}
tasks {
    shadowJar {
        archiveClassifier.set("")
        archiveBaseName.set("ThreeSeries-Cosmetics")
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "module-info.class")
    }
    assemble { dependsOn(shadowJar) }
}
