package io.github.obabasamich.tidyfolders.mixin.pack;
// Based on Organize by Creeperkatze (LGPL-3.0), relicensed under GPL-3.0 as part of Tidy Folders.

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.obabasamich.tidyfolders.gui.FolderStyle;
import io.github.obabasamich.tidyfolders.gui.FolderToolbar;
import io.github.obabasamich.tidyfolders.gui.screen.FolderNameScreen;
import io.github.obabasamich.tidyfolders.pack.PackFolderScreen;
import io.github.obabasamich.tidyfolders.pack.PackFolders;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;
import java.util.stream.Stream;

@Mixin(PackSelectionScreen.class)
public abstract class PackSelectionScreenMixin extends Screen implements PackFolderScreen {
    @Shadow
    @Final
    private Path packDir;
    @Shadow
    private @Nullable EditBox search;

    @Shadow
    public abstract void onClose();

    @Shadow
    protected abstract void repositionElements();

    @Unique
    private String tidyfolders$folder = "";
    /**
     * The drag and drop hint under the title, which shows the open folder's path instead while one is open.
     */
    @Unique
    private @Nullable StringWidget tidyfolders$hint;
    @Unique
    private @Nullable Component tidyfolders$hintText;
    @Unique
    private @Nullable FolderToolbar tidyfolders$toolbar;

    protected PackSelectionScreenMixin(Component title) {
        super(title);
    }

    @Override
    public String tidyfolders$getFolder() {
        return this.tidyfolders$folder;
    }

    @Override
    public void tidyfolders$setFolder(String folder) {
        this.tidyfolders$folder = folder;
    }

    @ModifyExpressionValue(method = "*", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/packs/PackSelectionScreen;packDir:Ljava/nio/file/Path;", opcode = Opcodes.GETFIELD))
    private Path tidyfolders$openFolderDir(Path packDir) {
        return PackFolders.directory(packDir, this.tidyfolders$folder);
    }

    @WrapOperation(method = "filterEntries", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/packs/TransferableSelectionList;updateList(Ljava/util/stream/Stream;Lnet/minecraft/client/gui/screens/packs/PackSelectionModel$EntryBase;)V"))
    private void tidyfolders$showFolder(TransferableSelectionList list, Stream<PackSelectionModel.Entry> entries, PackSelectionModel.@Nullable EntryBase transferredEntry, Operation<Void> original, @Local(argsOnly = true) String search) {
        PackFolders.show((PackSelectionScreen) (Object) this, list, search, entries, shown -> original.call(list, shown, transferredEntry));
        this.tidyfolders$updateFolderWidgets();
    }

    /**
     * Keeps the drag and drop hint, the second line of the header, so it can show the path.
     */
    @ModifyArg(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;", ordinal = 1))
    private LayoutElement tidyfolders$keepHint(LayoutElement hint) {
        if (hint instanceof StringWidget widget) {
            this.tidyfolders$hint = widget;
            this.tidyfolders$hintText = widget.getMessage();
        }
        return hint;
    }

    /**
     * Adds the shared folder buttons, only for resource packs: data pack folders stay vanilla.
     */
    @Inject(method = "init", at = @At("TAIL"))
    private void tidyfolders$addToolbar(CallbackInfo ci) {
        if (!PackFolders.isResourcePackDirectory(this.packDir)) {
            return;
        }
        PackSelectionScreen screen = (PackSelectionScreen) (Object) this;
        this.tidyfolders$toolbar = new FolderToolbar(this, new FolderToolbar.Target(
                () -> {
                    if (this.tidyfolders$folder.isEmpty()) {
                        return false;
                    }
                    PackFolders.open(screen, PackFolders.parent(this.tidyfolders$folder));
                    return true;
                },
                this::onClose,
                () -> this.tidyfolders$folder.isEmpty(),
                () -> PackFolders.selectedPackFile(screen) != null,
                () -> PackFolders.moveSelectedPack(screen, PackFolders.parent(this.tidyfolders$folder)),
                () -> this.minecraft.gui.setScreen(new FolderNameScreen(this, name -> {
                    PackFolders.createFolder(this.packDir.resolve(this.tidyfolders$folder), name);
                    ((PackSelectionScreenAccessor) screen).tidyfolders$reload();
                })),
                () -> this.search != null && !this.search.getValue().isBlank()), this::addRenderableWidget);
        this.tidyfolders$updateFolderWidgets();
    }

    @Inject(method = "repositionElements", at = @At("RETURN"))
    private void tidyfolders$repositionToolbar(CallbackInfo ci) {
        if (this.tidyfolders$toolbar != null) {
            this.tidyfolders$toolbar.reposition();
        }
    }

    // The selection has no callback, so the buttons follow it every tick
    @Inject(method = "tick", at = @At("HEAD"))
    private void tidyfolders$updateToolbar(CallbackInfo ci) {
        if (this.tidyfolders$toolbar != null) {
            this.tidyfolders$toolbar.update();
        }
    }

    @Unique
    private void tidyfolders$updateFolderWidgets() {
        if (this.tidyfolders$toolbar == null) {
            return;
        }
        this.tidyfolders$toolbar.update();
        if (this.tidyfolders$hint != null && this.tidyfolders$hintText != null) {
            this.tidyfolders$hint.setMessage(this.tidyfolders$folder.isEmpty() ? this.tidyfolders$hintText : FolderStyle.path(PackFolders.segments(this.tidyfolders$folder)));
            // The header centers its lines by width, so it is laid out again for the new text
            this.repositionElements();
        }
    }

    /**
     * Escape goes up one folder before it closes the screen, like on the world and server screens.
     */
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isEscape() && this.tidyfolders$toolbar != null && !this.tidyfolders$folder.isEmpty()) {
            PackFolders.open((PackSelectionScreen) (Object) this, PackFolders.parent(this.tidyfolders$folder));
            return true;
        }
        return super.keyPressed(event);
    }
}
