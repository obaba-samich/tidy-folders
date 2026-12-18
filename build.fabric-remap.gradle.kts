import java.util.Properties

// Fabric before 26.1, when Minecraft was still obfuscated: Loom remaps it to Mojang's names
plugins {
    id("net.fabricmc.fabric-loom-remap")
}

val minecraft = name.substringBeforeLast('-')
val deps = Properties().apply { rootProject.file("gradle/mc/$minecraft.properties").reader().use(::load) }
fun dep(key: String): String = deps.getProperty(key) ?: error("gradle/mc/$minecraft.properties has no $key")
fun prop(key: String): String = rootProject.property(key).toString()
val javaVersion = dep("java").toInt()
val releaseVersion = "${prop("mod_version")}+$minecraft"

version = "$releaseVersion-fabric"
group = prop("maven_group")
base.archivesName = prop("archives_base_name")

repositories {
    maven("https://maven.terraformersmc.com/releases/")
    maven("https://repo.essential.gg/repository/maven-public/")
}

// The access widener is written against Mojang's names, which Loom calls "named" here
val accessWidener = layout.buildDirectory.file("tidyfolders.accesswidener").get().asFile.apply {
    parentFile.mkdirs()
    var text = rootProject.file("src/main/resources/tidyfolders.accesswidener").readText().replaceFirst("accessWidener v1 official", "accessWidener v2 named")
    // ServerSelectionList.Entry.matches only exists from 1.21.9
    val patch = minecraft.removePrefix("1.21").removePrefix(".").toIntOrNull() ?: 0
    if (minecraft.startsWith("1.21") && patch < 9) {
        text = text.lines().filterNot { "ServerSelectionList\$Entry   matches" in it }.joinToString("\n")
    }
    // PackSelectionModel.EntryBase was private in 1.21.1
    if (minecraft == "1.21.1") text += "\naccessible class net/minecraft/client/gui/screens/packs/PackSelectionModel\$EntryBase\n"
    writeText(text)
}

loom {
    accessWidenerPath = accessWidener
    runs.configureEach {
        runDir("../../run/$minecraft-fabric")
        if (project.hasProperty("tidyfolders.selftest")) {
            property("tidyfolders.selftest", "true")
        }
    }
}

dependencies {
    // Annotations only; older Minecraft versions don't ship jspecify
    compileOnly("org.jspecify:jspecify:1.0.0")
    minecraft("com.mojang:minecraft:${dep("minecraft")}")
    mappings(loom.officialMojangMappings())
    modImplementation("net.fabricmc:fabric-loader:${dep("fabric_loader")}")
    testImplementation("net.fabricmc:fabric-loader-junit:${dep("fabric_loader")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${dep("fabric_api")}")
    modImplementation("com.terraformersmc:modmenu:${dep("modmenu")}")
    // Only Essential's own API is used; remapping its jar fails, so it is left out of the remap classpath
    compileOnly("gg.essential:essential-${deps.getProperty("essential_minecraft") ?: minecraft}-fabric:${dep("essential")}")
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = javaVersion
}

tasks.named<ProcessResources>("processResources") {
    val properties = mapOf("version" to releaseVersion, "fabric_minecraft" to dep("fabric_minecraft"), "fabric_loader" to dep("fabric_loader"), "java" to javaVersion)
    inputs.properties(properties)
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "META-INF/accesstransformer.cfg", "pack.mcmeta")
    filesMatching("fabric.mod.json") { expand(properties) }
    exclude { it.relativePath.pathString == "tidyfolders.accesswidener" && it.file != accessWidener }
    from(accessWidener)
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE")) { rename { "LICENSE_tidyfolders" } }
    from(rootProject.file("licenses")) { into("licenses") }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}

// The self-test on the built jar, in a production-like launch (scripts/selftest.sh runs it headless)
tasks.register<net.fabricmc.loom.task.prod.ClientProductionRunTask>("runProductionSelfTest") {
    mods.from(tasks.named("remapJar"))
    jvmArgs.add("-Dtidyfolders.selftest=true")
    runDir = rootProject.layout.projectDirectory.dir("run/$minecraft-fabric")
    useXVFB = false
}
