package io.github.obabasamich.tidyfolders.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Drag and drop of list entries onto folders, the same on every screen: grab an entry by its name (the icon keeps its
 * own buttons), drop it on a folder row to move it in, or on the back button to move it to the parent folder.
 */
public final class FolderDrag {
    /**
     * How far the mouse has to move before a press becomes a drag, so normal clicks still select.
     */
    private static final double THRESHOLD = 6;
    private static final int TARGET_COLOR = 0x6060A0FF;

    private ObjectSelectionList.@Nullable Entry<?> dragged;
    private @Nullable Component label;
    private double startX;
    private double startY;
    private boolean active;

    /**
     * Remembers the entry under the mouse as a possible drag. Call on every mouse press.
     */
    public void press(ObjectSelectionList<?> list, double x, double y, Predicate<ObjectSelectionList.Entry<?>> draggable, Function<ObjectSelectionList.Entry<?>, Component> labelOf) {
        reset();
        ObjectSelectionList.Entry<?> entry = entryAt(list, x, y);
        if (entry != null && x >= EntryBox.x(list, entry) + FolderStyle.ICON_SIZE && draggable.test(entry)) {
            dragged = entry;
            label = labelOf.apply(entry);
            startX = x;
            startY = y;
        }
    }

    /**
     * @return whether a drag is going on, in which case the screen should not pass the event on
     */
    public boolean drag(double x, double y) {
        if (dragged != null && !active && Math.hypot(x - startX, y - startY) >= THRESHOLD) {
            active = true;
        }
        return active;
    }

    /**
     * Ends a drag. Drops on a folder of {@code list} accepted by {@code isFolder}, or on the parent folder when
     * {@code overBack} says the mouse is over the back button.
     *
     * @return whether a drag ended here, in which case the screen should not pass the event on
     */
    public boolean release(ObjectSelectionList<?> list, double x, double y, Predicate<ObjectSelectionList.Entry<?>> isFolder, BiConsumer<ObjectSelectionList.Entry<?>, ObjectSelectionList.Entry<?>> dropOnFolder, boolean overBack, Consumer<ObjectSelectionList.Entry<?>> dropOnBack) {
        boolean wasActive = active;
        ObjectSelectionList.Entry<?> entry = dragged;
        reset();
        if (!wasActive || entry == null) {
            return false;
        }
        ObjectSelectionList.Entry<?> target = list.isMouseOver(x, y) ? entryAt(list, x, y) : null;
        if (target != null && target != entry && isFolder.test(target)) {
            dropOnFolder.accept(entry, target);
        } else if (overBack) {
            dropOnBack.accept(entry);
        }
        return true;
    }

    /**
     * Draws the dragged entry's name at the mouse and highlights the folder it would land in.
     */
    public void draw(GuiGraphicsExtractor graphics, ObjectSelectionList<?> list, int mouseX, int mouseY, Predicate<ObjectSelectionList.Entry<?>> isFolder) {
        if (!active || dragged == null || label == null) {
            return;
        }
        ObjectSelectionList.Entry<?> target = list.isMouseOver(mouseX, mouseY) ? entryAt(list, mouseX, mouseY) : null;
        if (target != null && target != dragged && isFolder.test(target)) {
            graphics.fill(EntryBox.x(list, target), EntryBox.y(list, target), EntryBox.right(list, target), EntryBox.y(list, target) + EntryBox.height(list, target), TARGET_COLOR);
        }
        Draw.tooltip(graphics, label, mouseX, mouseY);
    }

    public boolean isActive() {
        return active;
    }

    private void reset() {
        dragged = null;
        label = null;
        active = false;
    }

    private static ObjectSelectionList.@Nullable Entry<?> entryAt(ObjectSelectionList<?> list, double x, double y) {
        for (ObjectSelectionList.Entry<?> entry : list.children()) {
            if (entry.isMouseOver(x, y)) {
                return entry;
            }
        }
        return null;
    }
}
