import java.util.Properties

plugins {
    java
    id("net.minecraftforge.gradle")
}

val minecraftVersion = name.substringBeforeLast('-')
val deps = Properties().apply { rootProject.file("gradle/mc/$minecraftVersion.properties").reader().use(::load) }
fun dep(key: String): String = deps.getProperty(key) ?: error("gradle/mc/$minecraftVersion.properties has no $key")
fun prop(key: String): String = rootProject.property(key).toString()
val javaVersion = dep("java").toInt()
val releaseVersion = "${prop("mod_version")}+$minecraftVersion"

version = "$releaseVersion-forge"
group = prop("maven_group")
base.archivesName = prop("archives_base_name")


// The access transformer, plus what only older versions need: ServerSelectionList.Entry.matches was package-private
// before 26.2 (vanilla's own overrides are opened too, so the recompiled game stays valid)
val accessTransformerFile = layout.buildDirectory.file("accesstransformer.cfg").get().asFile.apply {
    parentFile.mkdirs()
    var text = rootProject.file("src/main/resources/META-INF/accesstransformer.cfg").readText()
    if (minecraftVersion.startsWith("1.") || minecraftVersion.startsWith("26.1")) {
        text += listOf("", "LANHeader", "NetworkServerEntry", "OnlineServerEntry").joinToString("") {
            "protected net.minecraft.client.gui.screens.multiplayer.ServerSelectionList\$Entry".replace("Entry", if (it.isEmpty()) "Entry" else it) +
                " matches(Lnet/minecraft/client/gui/screens/multiplayer/ServerSelectionList\$Entry;)Z\n"
        }
    }
    // PackSelectionModel.EntryBase was private in 1.21.1
    if (minecraftVersion == "1.21.1") text += "public net.minecraft.client.gui.screens.packs.PackSelectionModel\$EntryBase\n"
    writeText(text)
}

minecraft {
    if (minecraftVersion.startsWith("1.")) {
        mappings("official", minecraftVersion)
    }
    accessTransformer = files(accessTransformerFile)
    runs {
        register("client") {
            workingDir = rootProject.layout.projectDirectory.dir("run/$minecraftVersion-forge")
            // In a dev run Forge doesn't read MixinConfigs from a jar manifest
            args("--mixin.config", "tidyfolders.mixins.json")
            if (project.hasProperty("tidyfolders.selftest")) {
                systemProperty("tidyfolders.selftest", "true")
            }
        }
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

dependencies {
    // Annotations only; older Minecraft versions don't ship jspecify
    compileOnly("org.jspecify:jspecify:1.0.0")
    implementation(minecraft.dependency("net.minecraftforge:forge:${dep("forge")}"))
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaVersion
}

sourceSets["test"].java.setSrcDirs(emptyList<File>())
sourceSets["test"].resources.setSrcDirs(emptyList<File>())

// The Minecraft versions a jar accepts: 26.x patch releases too (like Fabric's ~26.3), 1.21.x exactly
fun minecraftRange(version: String): String = if (version.startsWith("1.")) "[$version]" else {
    val (major, minor) = version.split('.').map(String::toInt)
    "[$version,$major.${minor + 1})"
}

tasks.named<ProcessResources>("processResources") {
    // The source copy is replaced by the generated one
    exclude { it.relativePath.pathString == "META-INF/accesstransformer.cfg" && it.file != accessTransformerFile }
    from(accessTransformerFile) { into("META-INF") }
    val properties = mapOf(
        "version" to releaseVersion,
        "minecraft_range" to minecraftRange(minecraftVersion),
        "forge_major" to dep("forge").substringAfter('-').substringBefore('.'),
    )
    inputs.properties(properties)
    exclude("fabric.mod.json", "*.accesswidener", "META-INF/neoforge.mods.toml")
    filesMatching("META-INF/mods.toml") { expand(properties) }
}

tasks.named<Jar>("jar") {
    // Forge finds mixin configs through the jar manifest
    manifest.attributes("MixinConfigs" to "tidyfolders.mixins.json")
    from(rootProject.file("LICENSE")) { rename { "LICENSE_tidyfolders" } }
    from(rootProject.file("licenses")) { into("licenses") }
}

// Forge's dev launcher sees resources and classes as two mods unless they share a folder
sourceSets.main.get().output.setResourcesDir(sourceSets.main.get().java.destinationDirectory.get().asFile)
