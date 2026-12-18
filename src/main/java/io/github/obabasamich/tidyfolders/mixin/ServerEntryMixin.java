package io.github.obabasamich.tidyfolders.mixin;

import io.github.obabasamich.tidyfolders.gui.MultiplayerServerListWidgetAccessor;
import io.github.obabasamich.tidyfolders.mixin.accessor.JoinMultiplayerScreenAccessor;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerSelectionList.OnlineServerEntry.class)
public abstract class ServerEntryMixin {
    // Not this$0: Loom names that synthetic field differently on obfuscated versions
    @Shadow
    @Final
    private JoinMultiplayerScreen screen;

    private MultiplayerServerListWidgetAccessor tidyfolders_list() {
        return (MultiplayerServerListWidgetAccessor) ((JoinMultiplayerScreenAccessor) screen).getServerSelectionList();
    }

    /**
     * Gets the size of our entry list instead of the vanilla one.
     */
    // The row is drawn by render before 1.21.9
    //? if >=1.21.9 {
    @Redirect(method = {"extractContent", "keyPressed", "mouseClicked"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ServerList;size()I"))
    //?} else {
    /*@Redirect(method = {"render", "keyPressed", "mouseClicked"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ServerList;size()I"))
    *///?}
    private int tidyfolders_size(ServerList instance) {
        return tidyfolders_list().tidyfolders_getCurrentEntries().size();
    }

    /**
     * Swaps entries with our entry list instead of the vanilla one.
     */
    @Inject(method = "swap", at = @At(value = "HEAD"), cancellable = true)
    private void tidyfolders_swapEntries(int i, int j, CallbackInfo ci) {
        tidyfolders_list().tidyfolders_swapEntries(i, j);
        ci.cancel();
    }
}