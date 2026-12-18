package io.github.obabasamich.tidyfolders.mixin.accessor;

import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(JoinMultiplayerScreen.class)
public interface JoinMultiplayerScreenAccessor {
    // Only from 1.21.9, when the screen got a layout
    //? if >=1.21.9 {
    @Accessor
    HeaderAndFooterLayout getLayout();
    //?}

    @Accessor
    ServerSelectionList getServerSelectionList();
}
