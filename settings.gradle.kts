pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.ornithemc.net/releases/")
        maven("https://maven.ornithemc.net/snapshots/")
    }
}

rootProject.name = "ViaFabric"

include("viafabric-mc1122")

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
