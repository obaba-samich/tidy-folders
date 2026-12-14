package io.github.obabasamich.tidyfolders.mixin;

import io.github.obabasamich.tidyfolders.TidyFolders;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
//? if >=26.2 {
import net.minecraft.client.gui.Gui;
//?} else {
/*import net.minecraft.client.Minecraft;
*///?}
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Gui.setScreen was Minecraft.setScreen before 26.2
//? if >=26.2 {
@Mixin(Gui.class)
//?} else {
/*@Mixin(Minecraft.class)
*///?}
public abstract class GuiMixin {
    @WrapOperation(method = "setScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;removed()V"))
    private void tidyfolders_passNewScreenToRemoved(Screen screen, Operation<Void> original, @Local(argsOnly = true) Screen newScreen) {
        Screen previous = TidyFolders.REMOVED_NEW_SCREEN.get();
        TidyFolders.REMOVED_NEW_SCREEN.set(newScreen);
        try {
            original.call(screen);
        } finally {
            TidyFolders.REMOVED_NEW_SCREEN.set(previous);
        }
    }
}
