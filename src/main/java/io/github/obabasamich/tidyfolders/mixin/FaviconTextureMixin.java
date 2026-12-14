package io.github.obabasamich.tidyfolders.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import io.github.obabasamich.tidyfolders.gui.IconPixels;
import net.minecraft.client.gui.screens.FaviconTexture;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Keeps the pixels of uploaded icons so custom icons can be copied and saved on every version
@Mixin(FaviconTexture.class)
public abstract class FaviconTextureMixin implements IconPixels {
    @Unique
    private @Nullable NativeImage tidyfolders$pixels;

    @Inject(method = "upload", at = @At("HEAD"))
    private void tidyfolders$keepPixels(NativeImage image, CallbackInfo ci) {
        tidyfolders$dropPixels();
        tidyfolders$pixels = new NativeImage(image.format(), image.getWidth(), image.getHeight(), false);
        tidyfolders$pixels.copyFrom(image);
    }

    @Inject(method = {"clear", "close"}, at = @At("HEAD"))
    private void tidyfolders$clearPixels(CallbackInfo ci) {
        tidyfolders$dropPixels();
    }

    @Unique
    private void tidyfolders$dropPixels() {
        if (tidyfolders$pixels != null) {
            tidyfolders$pixels.close();
            tidyfolders$pixels = null;
        }
    }

    @Override
    public @Nullable NativeImage tidyfolders$pixels() {
        return tidyfolders$pixels;
    }
}
