package io.github.obabasamich.tidyfolders.gui;

import com.mojang.blaze3d.platform.NativeImage;
import org.jetbrains.annotations.Nullable;

/**
 * A copy of the image last uploaded to a {@link net.minecraft.client.gui.screens.FaviconTexture}, kept by
 * {@link io.github.obabasamich.tidyfolders.mixin.FaviconTextureMixin}. Since 26.4 the game can't hand the pixels back.
 */
public interface IconPixels {
    @Nullable NativeImage tidyfolders$pixels();
}
