package io.github.obabasamich.tidyfolders.mixin.accessor;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SelectWorldScreen.class)
public interface SelectWorldScreenAccessor {
    @Accessor
    WorldSelectionList getList();

    // Only from 1.21.9, when the screen got a layout
    //? if >=1.21.9 {
    @Invoker
    void invokeRepositionElements();
    //?}

    @Accessor
    EditBox getSearchBox();
}
