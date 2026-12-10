plugins { id("com.gradleup.shadow") }
dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly(project(":threeseries-core"))
    implementation("net.dv8tion:JDA:5.6.1")
    compileOnly("org.apache.logging.log4j:log4j-core:2.24.1")
}
tasks {
    shadowJar {
        archiveClassifier.set("")
        archiveBaseName.set("ThreeSeries-Discord")
        // Don't relocate JDA — keep its types stable so other plugins can soft-dep on them
        exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA", "module-info.class")
    }
    assemble { dependsOn(shadowJar) }
}
