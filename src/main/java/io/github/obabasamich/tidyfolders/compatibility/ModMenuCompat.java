//? if fabric {
package io.github.obabasamich.tidyfolders.compatibility;

import io.github.obabasamich.tidyfolders.gui.screen.TidyFoldersOptionsScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuCompat implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return TidyFoldersOptionsScreen::new;
    }
}
//?}
