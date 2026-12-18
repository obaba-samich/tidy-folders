package io.github.obabasamich.tidyfolders.mixin.pack;
// Based on Organize by Creeperkatze (LGPL-3.0), relicensed under GPL-3.0 as part of Tidy Folders.

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.obabasamich.tidyfolders.gui.FolderStyle;
import io.github.obabasamich.tidyfolders.gui.FolderToolbar;
import io.github.obabasamich.tidyfolders.gui.FolderDrag;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.obabasamich.tidyfolders.pack.PackFolderEntry;

import io.github.obabasamich.tidyfolders.gui.screen.PackFolderEditScreen;
import io.github.obabasamich.tidyfolders.pack.PackFolderScreen;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.option.TidyFoldersOptions;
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
    //? if >=1.21.9 {
    @Shadow
    private @Nullable EditBox search;
    //?} else {
    /*// No search box before 1.21.9
    @Unique
    private final @Nullable EditBox search = null;
    *///?}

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
    @Unique
    private final FolderDrag tidyfolders$drag = new FolderDrag();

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
        if (PackFolders.isResourcePackDirectory(this.packDir)) {
            TidyFolders.getInstance().options.lastPackFolder = folder;
        }
    }

    @ModifyExpressionValue(method = "*", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/packs/PackSelectionScreen;packDir:Ljava/nio/file/Path;", opcode = Opcodes.GETFIELD))
    private Path tidyfolders$openFolderDir(Path packDir) {
        return PackFolders.directory(packDir, this.tidyfolders$folder);
    }

    //? if >=1.21.9 {
    @WrapOperation(method = "filterEntries", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/packs/TransferableSelectionList;updateList(Ljava/util/stream/Stream;Lnet/minecraft/client/gui/screens/packs/PackSelectionModel$EntryBase;)V"))
    private void tidyfolders$showFolder(TransferableSelectionList list, Stream<PackSelectionModel.Entry> entries, PackSelectionModel.@Nullable EntryBase transferredEntry, Operation<Void> original, @Local(argsOnly = true) String search) {
        PackFolders.show((PackSelectionScreen) (Object) this, list, search, entries, shown -> original.call(list, shown, transferredEntry));
        this.tidyfolders$updateFolderWidgets();
    }
    //?} else {
    /*// Before 1.21.9 the screen fills each list itself and there is no search
    @WrapOperation(method = "populateLists", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/packs/PackSelectionScreen;updateList(Lnet/minecraft/client/gui/screens/packs/TransferableSelectionList;Ljava/util/stream/Stream;)V"))
    private void tidyfolders$showFolder(PackSelectionScreen screen, TransferableSelectionList list, Stream<PackSelectionModel.Entry> entries, Operation<Void> original) {
        PackFolders.show(screen, list, "", entries, shown -> original.call(screen, list, shown));
        this.tidyfolders$updateFolderWidgets();
    }
    *///?}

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
        if (this.tidyfolders$toolbar == null) {
            tidyfolders$openLastFolder();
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
                () -> PackFolders.selectedFile(screen) != null,
                () -> PackFolders.moveSelected(screen, PackFolders.parent(this.tidyfolders$folder)),
                () -> this.minecraft.gui.setScreen(PackFolderEditScreen.create(screen, this.tidyfolders$folder)),
                () -> this.tidyfolders$selectedFolder() != null,
                () -> {
                    PackFolderEntry selected = this.tidyfolders$selectedFolder();
                    if (selected != null) {
                        this.minecraft.gui.setScreen(PackFolderEditScreen.edit(screen, selected.getFolder()));
                    }
                },
                () -> this.search != null && !this.search.getValue().isBlank()), this::addRenderableWidget);
        this.tidyfolders$updateFolderWidgets();
    }

    /**
     * Opens the folder that was open last time, if it is still there. Only on the first init, not when resized.
     */
    @Unique
    private void tidyfolders$openLastFolder() {
        TidyFoldersOptions options = TidyFolders.getInstance().options;
        String last = options.lastPackFolder;
        if (!options.rememberFolder.get() || last.isEmpty()) {
            return;
        }
        if (PackFolders.isSafeFolder(this.packDir, last)) {
            PackFolders.open((PackSelectionScreen) (Object) this, last);
        } else {
            options.lastPackFolder = "";
        }
    }

    @Inject(method = "onClose", at = @At("HEAD"))
    private void tidyfolders$saveLastFolder(CallbackInfo ci) {
        if (PackFolders.isResourcePackDirectory(this.packDir)) {
            TidyFolders.getInstance().options.save();
        }
    }

    @Unique
    private @Nullable PackFolderEntry tidyfolders$selectedFolder() {
        TransferableSelectionList available = ((PackSelectionScreenAccessor) this).tidyfolders$getAvailablePackList();
        return available != null && available.getSelected() instanceof PackFolderEntry folder ? folder : null;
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

    /**
     * Starts dragging a pack or folder of the available list by its name. Enabled packs can't be dragged.
     */
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        TransferableSelectionList available = ((PackSelectionScreenAccessor) this).tidyfolders$getAvailablePackList();
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && available != null && this.tidyfolders$toolbar != null && (this.search == null || this.search.getValue().isBlank())) {
            PackSelectionScreen screen = (PackSelectionScreen) (Object) this;
            this.tidyfolders$drag.press(available, event.x(), event.y(),
                    entry -> entry instanceof TransferableSelectionList.Entry listEntry && PackFolders.fileOf(screen, listEntry) != null,
                    entry -> entry instanceof TransferableSelectionList.Entry listEntry && PackFolders.fileOf(screen, listEntry) instanceof Path file
                            ? Component.literal(file.getFileName().toString()) : Component.empty());
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return this.tidyfolders$drag.drag(event.x(), event.y()) || super.mouseDragged(event, dx, dy);
    }

    /**
     * Drops a dragged pack or folder into a folder, or into the parent folder on the back button. The files are moved
     * and never replace anything.
     */
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        TransferableSelectionList available = ((PackSelectionScreenAccessor) this).tidyfolders$getAvailablePackList();
        PackSelectionScreen screen = (PackSelectionScreen) (Object) this;
        if (available != null && this.tidyfolders$toolbar != null && this.tidyfolders$drag.release(available, event.x(), event.y(), PackFolderEntry.class::isInstance,
                (entry, folder) -> PackFolders.moveEntry(screen, (TransferableSelectionList.Entry) entry, ((PackFolderEntry) folder).getFolder()),
                this.tidyfolders$toolbar.isOverBack(event.x(), event.y()),
                entry -> PackFolders.moveEntry(screen, (TransferableSelectionList.Entry) entry, PackFolders.parent(this.tidyfolders$folder)))) {
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    // 26.4 passes only the graphics, which knows the mouse and frame time
    //? if >=26.4 {
    /*public void extractRenderState(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTicks = graphics.partialTicks();
    *///?} else {
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
    //?}
        // 26.4 passes only the graphics, which knows the mouse and frame time
        //? if >=26.4 {
        /*super.extractRenderState(graphics);
        *///?} else {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        //?}
        TransferableSelectionList available = ((PackSelectionScreenAccessor) this).tidyfolders$getAvailablePackList();
        if (available != null) {
            this.tidyfolders$drag.draw(graphics, available, mouseX, mouseY, PackFolderEntry.class::isInstance);
        }
    }
}
