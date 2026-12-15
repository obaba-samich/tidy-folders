package io.github.obabasamich.tidyfolders.gui;

import io.github.obabasamich.tidyfolders.TidyFolders;
import net.minecraft.client.gui.components.AbstractWidget;

import java.lang.reflect.Method;

/**
 * FancyMenu finds a screen's buttons by position unless they carry an id, and our buttons move with the options. With
 * FancyMenu installed every widget implements its {@code UniqueWidget} interface, so the id is set through that,
 * looked up by reflection to avoid depending on FancyMenu.
 */
public final class FancyMenuCompat {
    private static final Method SET_ID = findSetId();

    private FancyMenuCompat() {
    }

    private static Method findSetId() {
        try {
            return Class.forName("de.keksuccino.fancymenu.util.rendering.ui.widget.UniqueWidget").getMethod("setWidgetIdentifierFancyMenu", String.class);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }

    public static void setId(AbstractWidget widget, String id) {
        if (SET_ID == null || !SET_ID.getDeclaringClass().isInstance(widget)) {
            return;
        }
        try {
            SET_ID.invoke(widget, id);
        } catch (ReflectiveOperationException e) {
            TidyFolders.LOGGER.warn("Couldn't give {} a FancyMenu id", id, e);
        }
    }
}
