plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom") version "1.19.7" apply false
}

stonecutter active "26.3-fabric"

stonecutter parameters {
    // //? if fabric, //? if neoforge, //? if forge
    constants.match(node.metadata.project.substringAfterLast('-'), "fabric", "neoforge", "forge")
}
