package io.github.obabasamich.tidyfolders.gui;

import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;

import java.util.List;

@SuppressWarnings("JavadocReference")
public interface MultiplayerServerListWidgetAccessor {
    /**
     * Loads and displays folders and servers from {@code organizable_servers.dat} and the vanilla server list. The vanilla server list stores the server entries while {@code organizable_servers.dat} stores the folder structure.
     */
    default void tidyfolders_loadFile() {}

    /**
     * Saves the folders and servers to {@code organizable_servers.dat}.
     */
    default void tidyfolders_saveFile() {}

    /**
     * Updates the displayed entries and saves the folders and servers to {@code organizable_servers.dat}.
     */
    default void tidyfolders_updateAndSave() {}

    default MultiplayerFolderEntry tidyfolders_getCurrentFolder() {return null;}

    default List<ServerSelectionList.Entry> tidyfolders_getCurrentEntries() {return null;}

    default boolean tidyfolders_isRootFolder() {return false;}

    default void tidyfolders_setPathWidget(StringWidget pathWidget) {}

    /**
     * The search box in the header. Servers are found by name or address, folders by name, in every folder.
     */
    default void tidyfolders_setSearchBox(EditBox searchBox) {}

    default boolean tidyfolders_isSearching() {return false;}

    /**
     * Shows the entries again without saving, for a new search.
     */
    default void tidyfolders_refresh() {}

    /**
     * Sets {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} and updates the displayed entries.
     *
     * @param folderEntry the new folder.
     */
    default void tidyfolders_setCurrentFolder(MultiplayerFolderEntry folderEntry) {}

    /**
     * Trys to set {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} to its parent and update the displayed entries.
     *
     * @return {@code true} if the folder has a parent and {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} was changed.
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
