package io.github.obabasamich.tidyfolders.mixin.accessor;

import net.minecraft.client.gui.components.AbstractSelectionList;
import org.spongepowered.asm.mixin.Mixin;
//? if <1.21.9 {
/*import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
*///?}

// Before 1.21.9 the list, not the entry, knows where each row is (see EntryBox); empty on newer versions
@Mixin(AbstractSelectionList.class)
public interface SelectionListRowsAccessor {
    //? if <1.21.9 {
    /*@Invoker("getRowTop")
    int tidyfolders$getRowTop(int index);

    @Accessor("itemHeight")
    int tidyfolders$getItemHeight();
    *///?}
}
