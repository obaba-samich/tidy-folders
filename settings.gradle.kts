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
    "26.3" to listOf("fabric", "neoforge", "forge"),
)

stonecutter {
    create(rootProject) {
        targets.forEach { (minecraft, loaders) ->
            loaders.forEach { loader ->
                version("$minecraft-$loader", minecraft).buildscript("build.$loader.gradle.kts")
            }
        }
        vcsVersion = "26.3-fabric"
    }
}
