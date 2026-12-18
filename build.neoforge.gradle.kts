import java.util.Properties

plugins {
    id("net.neoforged.moddev")
}

val minecraft = name.substringBeforeLast('-')
val deps = Properties().apply { rootProject.file("gradle/mc/$minecraft.properties").reader().use(::load) }
fun dep(key: String): String = deps.getProperty(key) ?: error("gradle/mc/$minecraft.properties has no $key")
fun prop(key: String): String = rootProject.property(key).toString()
val javaVersion = dep("java").toInt()
val releaseVersion = "${prop("mod_version")}+$minecraft"

version = "$releaseVersion-neoforge"
group = prop("maven_group")
base.archivesName = prop("archives_base_name")


// The access transformer, plus what only older versions need: ServerSelectionList.Entry.matches was package-private
// from 1.21.9, when it came, until 26.2 (vanilla's own overrides are opened too, so the recompiled game stays valid)
val accessTransformerFile = layout.buildDirectory.file("accesstransformer.cfg").get().asFile.apply {
    parentFile.mkdirs()
    var text = rootProject.file("src/main/resources/META-INF/accesstransformer.cfg").readText()
    if (minecraft.startsWith("26.1") || minecraft in setOf("1.21.9", "1.21.10", "1.21.11")) {
        text += listOf("", "LANHeader", "NetworkServerEntry", "OnlineServerEntry").joinToString("") {
            "protected net.minecraft.client.gui.screens.multiplayer.ServerSelectionList\$Entry".replace("Entry", if (it.isEmpty()) "Entry" else it) +
                " matches(Lnet/minecraft/client/gui/screens/multiplayer/ServerSelectionList\$Entry;)Z\n"
        }
    }
    // PackSelectionModel.EntryBase was private in 1.21.1
    if (minecraft == "1.21.1") text += "public net.minecraft.client.gui.screens.packs.PackSelectionModel\$EntryBase\n"
    writeText(text)
}

neoForge {
    version = dep("neoforge")
    accessTransformers.from(accessTransformerFile)
    mods {
        register("tidyfolders") {
            sourceSet(sourceSets["main"])
        }
    }
    runs {
        register("client") {
            client()
            gameDirectory = rootProject.layout.projectDirectory.dir("run/$minecraft-neoforge")
            if (project.hasProperty("tidyfolders.selftest")) {
                systemProperty("tidyfolders.selftest", "true")
            }
        }
    }
}

// ModDevGradle also reads the access transformer from the generated sources, so they must be generated first
tasks.named("createMinecraftArtifacts") { dependsOn("stonecutterGenerate") }

dependencies {
    // Annotations only; older Minecraft versions don't ship jspecify
    compileOnly("org.jspecify:jspecify:1.0.0")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaVersion
}

// The game test and unit tests run on Fabric; NeoForge is covered by the self-test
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
        "minecraft_range" to minecraftRange(minecraft),
        // Any NeoForge build for this Minecraft version; betas sort below releases, so a beta stays the floor
        "neoforge" to dep("neoforge").let { if ('-' in it) it else it.substringBeforeLast('.') },
    )
    inputs.properties(properties)
    exclude("fabric.mod.json", "*.accesswidener", "META-INF/mods.toml", "pack.mcmeta")
    filesMatching("META-INF/neoforge.mods.toml") { expand(properties) }
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE")) { rename { "LICENSE_tidyfolders" } }
    from(rootProject.file("licenses")) { into("licenses") }
}
