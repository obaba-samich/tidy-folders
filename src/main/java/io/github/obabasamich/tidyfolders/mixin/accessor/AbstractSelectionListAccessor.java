package io.github.obabasamich.tidyfolders.mixin.accessor;

import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.layouts.LayoutElement;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

/**
 * List internals: the pack screen adds folder rows above the packs.
 */
@Mixin(AbstractSelectionList.class)
public interface AbstractSelectionListAccessor {
    @Accessor("children")
    List<LayoutElement> tidyfolders$getChildren();

    //? if >=1.21.9 {
    @Invoker("repositionEntries")
    void tidyfolders$repositionEntries();
    //?}

}
