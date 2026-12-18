pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases/")
        maven("https://maven.minecraftforge.net/")
        maven("https://maven.kikugie.dev/releases/")
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("dev.kikugie.stonecutter") version "0.10"
}

rootProject.name = "tidy-folders"

// Every Minecraft version and the loaders built for it. Quilt loads the Fabric jar.
val targets = linkedMapOf(
    "1.21.1" to listOf("fabric", "neoforge", "forge"),
    "1.21.3" to listOf("fabric", "neoforge", "forge"),
    "1.21.4" to listOf("fabric", "neoforge", "forge"),
    "1.21.5" to listOf("fabric", "neoforge", "forge"),
    "1.21.8" to listOf("fabric", "neoforge", "forge"),
    "1.21.10" to listOf("fabric", "neoforge", "forge"),
    "1.21.11" to listOf("fabric", "neoforge", "forge"),
    "26.1.2" to listOf("fabric", "neoforge", "forge"),
    "26.2" to listOf("fabric", "neoforge", "forge"),
    "26.3" to listOf("fabric", "neoforge", "forge"),
    "26.4" to listOf("fabric", "neoforge", "forge"),
)

stonecutter {
    create(rootProject) {
        targets.forEach { (minecraft, loaders) ->
            loaders.forEach { loader ->
                // Fabric on obfuscated versions (before 26.1) needs Loom's remapping plugin
                val script = if (loader == "fabric" && minecraft.startsWith("1.")) "fabric-remap" else loader
                version("$minecraft-$loader", minecraft).buildscript("build.$script.gradle.kts")
            }
        }
        vcsVersion = "26.3-fabric"
    }
}
