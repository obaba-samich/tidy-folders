package io.github.obabasamich.tidyfolders.compatibility;

//? if fabric {
import gg.essential.api.EssentialAPI;
import io.github.obabasamich.tidyfolders.Platform;
//?}

public class Compatibility {
    // Essential's own multiplayer tabs replace the server list; Essential is only built against on Fabric
    public static boolean essential_preventMultiplayerFeatures() {
        //? if fabric {
        return Platform.isModLoaded("essential") && EssentialAPI.getConfig().getCurrentMultiplayerTab() != 0;
        //?} else {
        /*return false;
        *///?}
    }
}
