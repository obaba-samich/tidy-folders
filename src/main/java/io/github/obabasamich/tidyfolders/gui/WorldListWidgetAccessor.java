package io.github.obabasamich.tidyfolders.gui;

import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.gui.components.StringWidget;

import java.util.List;
import java.util.SortedMap;

@SuppressWarnings("JavadocReference")
public interface WorldListWidgetAccessor {
    /**
     * Saves the folders and worlds to {@code organizable_worlds.dat}.
     */
    default void tidyfolders_saveFile() {}

    /**
     * Updates the displayed entries and saves the folders and worlds to {@code organizable_worlds.dat}.
     */
    default void tidyfolders_updateAndSave() {}

    default SingleplayerFolderEntry tidyfolders_getCurrentFolder() {return null;}

    default List<AbstractSingleplayerEntry> tidyfolders_getCurrentNonWorldEntries() {return null;}

    default List<WorldSelectionList.WorldListEntry> tidyfolders_getCurrentWorldEntries() {return null;}

    default SortedMap<WorldSelectionList.WorldListEntry, SingleplayerFolderEntry> tidyfolders_getWorlds() {return null;}

    default boolean tidyfolders_isRootFolder() {return false;}

    default void tidyfolders_setPathWidget(StringWidget pathWidget) {}

    /**
     * Sets {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder} and updates the displayed entries.
     *
     * @param folderEntry the new folder.
     */
    default void tidyfolders_setCurrentFolder(SingleplayerFolderEntry folderEntry) {}

    /**
     * Trys to set {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder} to its parent and update the displayed entries.
     *
     * @return {@code true} if the folder has a parent and {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder} was changed.
     */
    default boolean tidyfolders_setCurrentFolderToParent() {return false;}

    /**
     * Swaps the entries at {@code i} and {@code j} and updates and saves the entries.
     *
     * @param i the index of the selected entry
     * @param j the index of the entry to swap with
     */
    default void tidyfolders_swapEntries(int i, int j) {}
}
