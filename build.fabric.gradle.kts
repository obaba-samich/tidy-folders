import java.util.Properties

plugins {
    id("net.fabricmc.fabric-loom")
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

loom {
    accessWidenerPath = rootProject.file("src/main/resources/tidyfolders.accesswidener")
    runs.configureEach {
        runDir("../../run/$minecraft-fabric")
        if (project.hasProperty("tidyfolders.selftest")) {
            property("tidyfolders.selftest", "true")
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${dep("minecraft")}")
    implementation("net.fabricmc:fabric-loader:${dep("fabric_loader")}")
    testImplementation("net.fabricmc:fabric-loader-junit:${dep("fabric_loader")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${dep("fabric_api")}")
    productionRuntimeMods("net.fabricmc.fabric-api:fabric-api:${dep("fabric_api")}")
    implementation("com.terraformersmc:modmenu:${dep("modmenu")}")
    compileOnly("gg.essential:essential-$minecraft-fabric:${dep("essential")}")
}

fabricApi {
    configureTests {
        createSourceSet = true
        modId = "tidy-folders-test"
        enableGameTests = false
        enableClientGameTests = true
        eula = true
    }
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
    val properties = mapOf("version" to releaseVersion, "minecraft" to minecraft)
    inputs.properties(properties)
    exclude("META-INF/neoforge.mods.toml", "META-INF/mods.toml", "META-INF/accesstransformer.cfg", "pack.mcmeta")
    filesMatching("fabric.mod.json") { expand(properties) }
}

tasks.named<Jar>("jar") {
    from(rootProject.file("LICENSE")) { rename { "LICENSE_tidyfolders" } }
    from(rootProject.file("licenses")) { into("licenses") }
}

tasks.named<Test>("test") {
    useJUnitPlatform()
}
