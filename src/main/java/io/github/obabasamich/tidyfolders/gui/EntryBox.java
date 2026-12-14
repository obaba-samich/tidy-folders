package io.github.obabasamich.tidyfolders.gui;

import net.minecraft.client.gui.components.ObjectSelectionList;
//? if <1.21.9 {
/*import io.github.obabasamich.tidyfolders.mixin.accessor.SelectionListRowsAccessor;
*///?}

/**
 * Where a list entry's content is on screen. Entries know this themselves since 1.21.9; before, the list did.
 */
public final class EntryBox {
    private EntryBox() {
    }

    public static int x(ObjectSelectionList<?> list, ObjectSelectionList.Entry<?> entry) {
        //? if >=1.21.9 {
        return entry.getContentX();
        //?} else {
        /*return list.getRowLeft();
        *///?}
    }

    public static int y(ObjectSelectionList<?> list, ObjectSelectionList.Entry<?> entry) {
        //? if >=1.21.9 {
        return entry.getContentY();
        //?} else {
        /*return ((SelectionListRowsAccessor) list).tidyfolders$getRowTop(list.children().indexOf(entry));
        *///?}
    }

    public static int right(ObjectSelectionList<?> list, ObjectSelectionList.Entry<?> entry) {
        //? if >=1.21.9 {
        return entry.getContentRight();
        //?} else {
        /*return list.getRowRight();
        *///?}
    }

    public static int height(ObjectSelectionList<?> list, ObjectSelectionList.Entry<?> entry) {
        //? if >=1.21.9 {
        return entry.getContentHeight();
        //?} else {
        /*return ((SelectionListRowsAccessor) list).tidyfolders$getItemHeight() - 4;
        *///?}
    }
}
