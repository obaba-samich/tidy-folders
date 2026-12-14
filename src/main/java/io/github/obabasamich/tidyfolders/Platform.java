package io.github.obabasamich.tidyfolders;

import java.nio.file.Path;
//? if fabric {
import net.fabricmc.loader.api.FabricLoader;
//?} else if neoforge {
/*import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
*///?} else {
/*import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
*///?}

// The few things that differ between the mod loaders
public final class Platform {
    private Platform() {
    }

    public static Path configDir() {
        //? if fabric {
        return FabricLoader.getInstance().getConfigDir();
        //?} else {
        /*return FMLPaths.CONFIGDIR.get();
        *///?}
    }

    public static boolean isModLoaded(String id) {
        //? if fabric {
        return FabricLoader.getInstance().isModLoaded(id);
        //?} else if neoforge {
        /*return ModList.get().isLoaded(id);
        *///?} else if >=26.2 {
        /*return ModList.isLoaded(id);
        *///?} else {
        /*return ModList.get().isLoaded(id);
        *///?}
    }
}
