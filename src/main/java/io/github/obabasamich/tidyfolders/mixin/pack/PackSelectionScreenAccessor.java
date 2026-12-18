package io.github.obabasamich.tidyfolders.mixin.pack;
// Based on Organize by Creeperkatze (LGPL-3.0), relicensed under GPL-3.0 as part of Tidy Folders.

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.nio.file.Path;

@Mixin(PackSelectionScreen.class)
public interface PackSelectionScreenAccessor {
	@Accessor("availablePackList")
	@Nullable TransferableSelectionList tidyfolders$getAvailablePackList();

	@Accessor("packDir")
	Path tidyfolders$getPackDir();

	@Accessor("model")
	PackSelectionModel tidyfolders$getModel();

	//? if >=1.21.9 {
	@Invoker("populateLists")
	void tidyfolders$populateLists(PackSelectionModel.@Nullable EntryBase transferredEntry);

	@Accessor("search")
	@Nullable EditBox tidyfolders$getSearch();
	//?} else {
	/*@Invoker("populateLists")
	void tidyfolders$populateLists();
	*///?}

	@Invoker("reload")
	void tidyfolders$reload();
}
