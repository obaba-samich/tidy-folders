package io.github.obabasamich.tidyfolders.gui;

import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public interface EntryWithIcon {
    default FaviconTexture getCustomIconTexture() {
        return null;
    }

    /**
     * Gets a custom icon which will be prioritized over the default icon.
     */
    default Optional<Identifier> getCustomIcon() {
        return Optional.empty();
    }

}
