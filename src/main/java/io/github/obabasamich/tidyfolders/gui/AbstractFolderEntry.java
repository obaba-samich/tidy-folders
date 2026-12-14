package io.github.obabasamich.tidyfolders.gui;

import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.option.TidyFoldersOptions;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public interface AbstractFolderEntry<T extends ObjectSelectionList<E>, E extends ObjectSelectionList.Entry<E>> extends AbstractEntry<T, E> {
    /**
     * Gets all entries contained in this folder.
     */
    List<E> getEntries();

    /**
     * Gets the button that moves the selected entry into this folder.
     *
     * @return the button that moves the selected entry into this folder
     */
    Button getButtonMoveInto();

    /**
     * {@inheritDoc}
     */
    @Override
    default void updateScreenButtonStates(Button selectButton, Button editButton, Button deleteButton, @Nullable Button recreateButton) {
        AbstractEntry.super.updateScreenButtonStates(selectButton, editButton, deleteButton, recreateButton);
        selectButton.setMessage(Component.translatable("tidyfolders:folder.openFolder"));
        selectButton.active = true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    default void updateButtonStates(@Nullable E selectedEntry) {
        getButtonMoveInto().active = selectedEntry != null && !(selectedEntry instanceof ServerSelectionList.LANHeader) && selectedEntry != this;
    }

    @Override
    default void draw(GuiGraphicsExtractor graphics, int index, int y, int x, int mouseX, int mouseY, boolean hovered, float partialTicks, String name, int listSize) {
        List<E> entries = getEntries();
        List<Component> details = new ArrayList<>();
        long servers = entries.stream().filter(ServerSelectionList.OnlineServerEntry.class::isInstance).count();
        if (servers > 0) {
            details.add(Component.translatable("tidyfolders:entry.servers", servers));
        }
        long worlds = entries.stream().filter(WorldSelectionList.WorldListEntry.class::isInstance).count();
        if (worlds > 0) {
            details.add(Component.translatable("tidyfolders:entry.worlds", worlds));
        }
        long folders = entries.stream().filter(AbstractFolderEntry.class::isInstance).count();
        if (folders > 0) {
            details.add(Component.translatable("tidyfolders:entry.folders", folders));
        }
        int total = countAll();
        if (total != entries.size()) {
            details.add(FolderStyle.total(total));
        }
        FolderStyle.text(graphics, name, FolderStyle.count(entries.size()), details, x, y, mouseX, mouseY);
        FolderStyle.icon(graphics, getCustomIcon().orElse(null), getColor(), x, y, FolderStyle.ICON_SIZE);
        renderEntry(graphics, index, y, x, mouseX, mouseY, hovered, listSize, true);
        Button buttonMoveInto = getButtonMoveInto();
        TidyFoldersOptions options = TidyFolders.getInstance().options;
        buttonMoveInto.setPosition(options.getValue(options.moveEntryIntoButtonX), y + options.moveEntryIntoButtonY.get());
        // 26.4 passes only the graphics, which knows the mouse and frame time
        //? if >=26.4 {
        /*buttonMoveInto.extractRenderState(graphics);
        *///?} else {
        buttonMoveInto.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        //?}
    }

    /**
     * Counts the worlds or servers in this folder and every folder inside it.
     */
    default int countAll() {
        int count = 0;
        for (E entry : getEntries()) {
            if (entry instanceof AbstractFolderEntry<?, ?> folder) {
                count += folder.countAll();
            } else if (!(entry instanceof AbstractEntry<?, ?>)) {
                count++;
            }
        }
        return count;
    }
}
