plugins {
    id("java")
    id("net.fabricmc.fabric-loom-remap") version "1.14-SNAPSHOT"
    id("ploceus") version "1.14-SNAPSHOT"
    id("xyz.wagyourtail.jvmdowngrader") version "1.3.3"
}

group = "com.viaversion.fabric"
description = "Client-side and server-side ViaVersion implementation for Fabric"
version = "${rootProject.extra["viafabric_version"]}+mc${rootProject.extra["minecraft_version"]}"

allprojects {
    apply(plugin = "java")
    apply(plugin = "net.fabricmc.fabric-loom-remap")
    apply(plugin = "ploceus")

    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
            vendor.set(JvmVendorSpec.ADOPTIUM)
        }
        withSourcesJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.release.set(8)
    }
    tasks.withType<JavaExec>().configureEach {
        javaLauncher.set(javaToolchains.launcherFor(java.toolchain))
    }

    version = rootProject.version
    group = rootProject.group

    repositories {
        mavenCentral()
        maven("https://repo.viaversion.com/")
        maven("https://maven.fabricmc.net/")
        maven("https://maven.ornithemc.net/releases/")
    }

    dependencies {
        implementation("com.viaversion:viaversion:${rootProject.extra["viaver_version"]}") {
            // transitive = false because Guava is conflicting on runClient
            isTransitive = false
        }
        modImplementation("net.fabricmc:fabric-loader:${rootProject.extra["loader_version"]}")
    }

    tasks.processResources {
        filesMatching("fabric.mod.json") {
            expand(rootProject.properties)
        }
    }
}

subprojects {
    loom {
        runs {
            named("client") {
                client()
                ideConfigGenerated(true)
                runDir("run")
            }
            named("server") {
                server()
                ideConfigGenerated(true)
                runDir("run")
            }
        }
    }

    dependencies {
        implementation(project(":")) {
            exclude(group = "net.fabricmc", module = "fabric-loader") // prevent duplicate fabric-loader on run
        }
    }
}

subprojects.forEach {
    rootProject.tasks.named("remapJar").configure {
        dependsOn("${it.path}:remapJar")
    }
}

val includeJ8 = configurations.create("includeJ8")

jvmdg.dg(includeJ8)

dependencies {
    // dummy version
    minecraft("com.mojang:minecraft:${rootProject.extra["minecraft_version"]}")
    mappings(ploceus.mcpMappings("stable", "1.12", "39"))

    includeJ8("com.viaversion:viaversion:${rootProject.extra["viaver_version"]}")

    testImplementation("org.testng:testng:6.13.1")
}

tasks {
    test {
        useTestNG()
    }

    remapJar.configure {
        nestedJars.from(includeJ8)
        subprojects.forEach { subproject ->
            subproject.tasks.matching { it.name == "remapJar" }.configureEach {
                nestedJars.from(this)
            }
        }
    }
}

defaultTasks("clean", "build")
