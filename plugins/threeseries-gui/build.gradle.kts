plugins {
    id("com.gradleup.shadow")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly(project(":threeseries-core"))
}

tasks {
    shadowJar {
        archiveClassifier.set("")
        archiveBaseName.set("ThreeSeries-GUI")
    }
    assemble {
        dependsOn(shadowJar)
    }
}
