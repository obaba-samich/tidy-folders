package io.github.obabasamich.tidyfolders.mixin.pack;
// Based on Organize by Creeperkatze (LGPL-3.0), relicensed under GPL-3.0 as part of Tidy Folders.

import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.pack.PackFolders;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;
import java.nio.file.Path;

// Vanilla only watches the pack folder and the folders directly inside it
@Mixin(targets = "net.minecraft.client.gui.screens.packs.PackSelectionScreen$Watcher")
public abstract class PackWatcherMixin {
	@Shadow
	@Final
	private Path packPath;

	@Shadow
	private void watchDir(Path packPath) throws IOException {
		throw new AssertionError();
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void tidyfolders$watchFolders(Path packPath, CallbackInfo ci) {
		this.tidyfolders$watchFolders();
	}

	// A change can be a new folder, which gets watched from now on
	@Inject(method = "pollForChanges", at = @At("RETURN"))
	private void tidyfolders$watchNewFolders(CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ()) {
			this.tidyfolders$watchFolders();
		}
	}

	@Unique
	private void tidyfolders$watchFolders() {
		PackFolders.watchFolders(this.packPath, folder -> {
			try {
				this.watchDir(folder);
			} catch (IOException e) {
				TidyFolders.LOGGER.warn("Failed to watch pack folder {} for changes", folder, e);
			}
		});
	}
}
