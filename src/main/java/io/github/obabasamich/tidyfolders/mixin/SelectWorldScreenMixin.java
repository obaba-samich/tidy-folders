package io.github.obabasamich.tidyfolders.mixin;

import io.github.obabasamich.tidyfolders.gui.WorldListWidgetAccessor;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.gui.AbstractEntry;
import io.github.obabasamich.tidyfolders.gui.FolderToolbar;
import io.github.obabasamich.tidyfolders.gui.FolderDrag;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import com.mojang.blaze3d.platform.InputConstants;

import io.github.obabasamich.tidyfolders.gui.AbstractSingleplayerEntry;
import io.github.obabasamich.tidyfolders.gui.SingleplayerFolderEntry;
import io.github.obabasamich.tidyfolders.gui.screen.AbstractEditEntryScreen;
import io.github.obabasamich.tidyfolders.gui.screen.SingleplayerEditEntryScreen;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Consumer;

@SuppressWarnings("JavadocReference")
@Mixin(SelectWorldScreen.class)
public abstract class SelectWorldScreenMixin extends Screen {
    // These buttons had other names before 26.1; aliases would not survive remapping on obfuscated versions
    //? if >=26.1 {
    @Shadow
    private Button playWorldButton;
    @Shadow
    private Button recreateButton;
    @Shadow
    private Button editButton;
    //?} else {
    /*@Shadow
    private Button selectButton;
    @Shadow
    private Button copyButton;
    @Shadow
    private Button renameButton;
    *///?}

    private Button tidyfolders$playWorldButton() {
        //? if >=26.1 {
        return playWorldButton;
        //?} else {
        /*return selectButton;
        *///?}
    }

    private Button tidyfolders$recreateButton() {
        //? if >=26.1 {
        return recreateButton;
        //?} else {
        /*return copyButton;
        *///?}
    }

    private Button tidyfolders$editButton() {
        //? if >=26.1 {
        return editButton;
        //?} else {
        /*return renameButton;
        *///?}
    }


    @Shadow
    @Final
    protected Screen lastScreen;
    @Shadow
    private WorldSelectionList list;
    @Shadow
    protected EditBox searchBox;
    @Shadow
    private Button deleteButton;

    /**
     * This is the vanilla cancel button because this is not saved in a vanilla field.
     */
    @Unique
    private Button tidyfolders_buttonCancel;
    /**
     * The shared folder buttons: back, move entry back, new folder and options.
     */
    @Unique
    private FolderToolbar tidyfolders_toolbar;
    @Unique
    private final FolderDrag tidyfolders_drag = new FolderDrag();
    /**
     * The path of the {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder}.
     * <p>
     * Only used for display. In the form of '{@code folder > child folder}'. Empty in the root folder.
     */
    @Unique
    private StringWidget tidyfolders_pathWidget;
    /**
     * A folder entry to store the folder that is currently being created.
     */
    @Unique
    @Nullable
    private AbstractSingleplayerEntry tidyfolders_newEntry;

    protected SelectWorldScreenMixin(Component title) {
        super(title);
    }

    /**
     * Adds the path of the {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder} to the header of the screen.
     *
     * @see #tidyfolders_pathWidget pathWidget
     */
    //? if >=1.21.9 {
    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/LinearLayout;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;", ordinal = 0))
    private void tidyfolders_modifyHeader(CallbackInfo ci, @Local(ordinal = 0) LinearLayout header) {
        if (tidyfolders_pathWidget == null) tidyfolders_pathWidget = new StringWidget(Component.empty(), font);
        header.addChild(tidyfolders_pathWidget);
    }
    //?} else {
    /*// Before 1.21.9 there is no header layout: the path goes under the title, and the search box and list move down
    @Inject(method = "init", at = @At("HEAD"))
    private void tidyfolders_modifyHeader(CallbackInfo ci) {
        Component path = tidyfolders_pathWidget == null ? Component.empty() : tidyfolders_pathWidget.getMessage();
        tidyfolders_pathWidget = new StringWidget(0, 20, width, 9, path, font).alignCenter();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void tidyfolders_placeHeader(CallbackInfo ci) {
        addRenderableWidget(tidyfolders_pathWidget);
        searchBox.setY(32);
        list.setRectangle(list.getWidth(), list.getBottom() - 56, list.getX(), 56);
    }
    *///?}

    // Where the footer buttons are made: their own method from 1.21.9, init before that
    //? if >=1.21.9 {
    private static final String TF_FOOTER = "createFooterButtons";
    //?} else {
    /*private static final String TF_FOOTER = "init";
    *///?}

    /**
     * Adds the 'back', 'move entry back', 'new folder', and 'options' buttons to the screen.
     * <p>
     * The 'back' button sets {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder} to its parent if there is one, otherwise to the parent screen.
     * The 'move entry back' button moves the selected entry to the parent folder.
     * The 'new folder' button opens a screen to create a new folder and stores it in {@link #tidyfolders_newEntry newFolder}.
     */
    //? if >=1.21.9 {
    @Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/worldselection/SelectWorldScreen;createFooterButtons(Ljava/util/function/Consumer;Lnet/minecraft/client/gui/screens/worldselection/WorldSelectionList;)V"))
    //?} else {
    /*@Inject(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;", ordinal = 0))
    *///?}
    private void tidyfolders_addButtons(CallbackInfo ci) {
        ((WorldListWidgetAccessor) list).tidyfolders_setPathWidget(tidyfolders_pathWidget);
        tidyfolders_toolbar = new FolderToolbar(this, new FolderToolbar.Target(
                () -> ((WorldListWidgetAccessor) list).tidyfolders_setCurrentFolderToParent(),
                () -> minecraft.gui.setScreen(lastScreen),
                () -> ((WorldListWidgetAccessor) list).tidyfolders_isRootFolder(),
                () -> list.getSelected() != null,
                () -> tidyfolders_moveSelectedBack(),
                () -> minecraft.gui.setScreen(new SingleplayerEditEntryScreen(this, this::tidyfolders_addEntry, type -> tidyfolders_newEntry = type.singleplayerEntry((SelectWorldScreen) (Object) this, ((WorldListWidgetAccessor) list).tidyfolders_getCurrentFolder()))),
                () -> list.getSelected() instanceof AbstractSingleplayerEntry,
                () -> {
                    if (list.getSelected() instanceof AbstractSingleplayerEntry entry) {
                        minecraft.gui.setScreen(new SingleplayerEditEntryScreen(this, this::tidyfolders_editEntry, entry));
                    }
                },
                () -> !searchBox.getValue().isEmpty()), this::addRenderableWidget);
    }

    @Unique
    private void tidyfolders_moveSelectedBack() {
        WorldSelectionList.Entry entry = list.getSelected();
        SingleplayerFolderEntry parentFolder = ((WorldListWidgetAccessor) list).tidyfolders_getCurrentFolder().getParent();
        if (entry instanceof WorldSelectionList.WorldListEntry worldEntry) {
            ((WorldListWidgetAccessor) list).tidyfolders_getWorlds().put(worldEntry, parentFolder);
            parentFolder.getWorldEntries().add(worldEntry);
            TidyFolders.sortWorldEntries(parentFolder.getWorldEntries());
            ((WorldListWidgetAccessor) list).tidyfolders_getCurrentWorldEntries().remove(worldEntry);
        } else if (entry instanceof AbstractSingleplayerEntry nonWorldEntry) {
            nonWorldEntry.setParent(parentFolder);
            parentFolder.getNonWorldEntries().add(nonWorldEntry);
            ((WorldListWidgetAccessor) list).tidyfolders_getCurrentNonWorldEntries().remove(nonWorldEntry);
        }
        list.setSelected(null);
        ((WorldListWidgetAccessor) list).tidyfolders_updateAndSave();
    }

    /**
     * Updates the positions of the added buttons according to the options. Called when the screen is reinitialized or resized.
     */
    // Before 1.21.9 the screen has no repositionElements of its own: a resize runs init again, which adds the toolbar
    //? if >=1.21.9 {
    @Inject(method = "repositionElements", at = @At("RETURN"))
    private void tidyfolders_refreshWidgetPositions(CallbackInfo ci) {
        // The list lays the screen out again when it gets the path widget, before the toolbar is made
        if (tidyfolders_toolbar != null) tidyfolders_toolbar.reposition();
    }
    //?}

    /**
     * Modifies the 'select' button to be able to open folders.
     */
    @Definition(id = "builder", method = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;")
    @Definition(id = "PLAY_WORLD", field = "Lnet/minecraft/world/level/storage/LevelSummary;PLAY_WORLD:Lnet/minecraft/network/chat/Component;")
    @Expression("builder(PLAY_WORLD, ?)")
    @ModifyArg(method = TF_FOOTER, at = @At("MIXINEXTRAS:EXPRESSION"))
    private Button.OnPress tidyfolders_modifySelectButton(Button.OnPress selectAction) {
        return button -> {
            if (list.getSelected() instanceof SingleplayerFolderEntry folderEntry) {
                ((WorldListWidgetAccessor) list).tidyfolders_setCurrentFolder(folderEntry);
            } else selectAction.onPress(button);
        };
    }

    /**
     * Modifies the 'edit' button to work with folders.
     */
    @Definition(id = "builder", method = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;")
    @Definition(id = "translatable", method = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;")
    @Expression("builder(translatable('selectWorld.edit'), ?)")
    @ModifyArg(method = TF_FOOTER, at = @At("MIXINEXTRAS:EXPRESSION"))
    private Button.OnPress tidyfolders_modifyEditButton(Button.OnPress editAction) {
        return button -> {
            if (list.getSelected() instanceof AbstractSingleplayerEntry entry) {
                minecraft.gui.setScreen(new SingleplayerEditEntryScreen(this, this::tidyfolders_editEntry, entry));
            } else editAction.onPress(button);
        };
    }

    /**
     * Modifies the 'delete' button to work with folders.
     */
    @Definition(id = "builder", method = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;")
    @Definition(id = "translatable", method = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;")
    @Expression("builder(translatable('selectWorld.delete'), ?)")
    @ModifyArg(method = TF_FOOTER, at = @At("MIXINEXTRAS:EXPRESSION"))
    private Button.OnPress tidyfolders_modifyDeleteButton(Button.OnPress deleteAction) {
        return button -> {
            if (list.getSelected() instanceof AbstractSingleplayerEntry entry) {
                boolean isFolder = entry instanceof SingleplayerFolderEntry;
                minecraft.gui.setScreen(new ConfirmScreen(this::tidyfolders_deleteEntry, Component.translatable("tidyfolders:entry.deleteEntryQuestion", entry.getType().text().getString()), Component.translatable(isFolder ? "tidyfolders:folder.deleteSingleplayerFolderWarning" : "tidyfolders:entry.deleteEntryWarning", entry.getName()), Component.translatable("selectWorld.deleteButton"), CommonComponents.GUI_CANCEL));
            } else deleteAction.onPress(button);
        };
    }

    /**
     * Saves the 'cancel' button instance in a field so its text can be changed.
     */
    @ModifyExpressionValue(method = TF_FOOTER, slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/network/chat/CommonComponents;GUI_BACK:Lnet/minecraft/network/chat/Component;", opcode = Opcodes.GETSTATIC)), at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Button$Builder;build()Lnet/minecraft/client/gui/components/Button;", ordinal = 0))
    private Button tidyfolders_setCancelButton(Button buttonCancel) {
        return tidyfolders_buttonCancel = buttonCancel;
    }

    /**
     * Modifies the 'cancel' button to set {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder} to its parent if there is one and prevent closing the screen.
     */
    @Definition(id = "builder", method = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;")
    @Definition(id = "GUI_BACK", field = "Lnet/minecraft/network/chat/CommonComponents;GUI_BACK:Lnet/minecraft/network/chat/Component;")
    @Expression("builder(GUI_BACK, ?)")
    @ModifyArg(method = TF_FOOTER, at = @At("MIXINEXTRAS:EXPRESSION"))
    private Button.OnPress tidyfolders_modifyCancelButton(Button.OnPress cancelAction) {
        return button -> {
            if (!((WorldListWidgetAccessor) list).tidyfolders_setCurrentFolderToParent()) cancelAction.onPress(button);
        };
    }

    /**
     * Adds the non-world entry stored in {@link #tidyfolders_newEntry newEntry} to {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder} and sets the screen back to this.
     */
    @Unique
    private void tidyfolders_addEntry(boolean confirmedAction) {
        if (confirmedAction) {
            ((WorldListWidgetAccessor) list).tidyfolders_getCurrentNonWorldEntries().add(tidyfolders_newEntry);
            ((WorldListWidgetAccessor) list).tidyfolders_updateAndSave();
            list.setSelected(tidyfolders_newEntry);
            tidyfolders_newEntry = null;
        }
        minecraft.gui.setScreen(this);
    }

    /**
     * Sets the screen back to this after finishing editing the selected non-world entry.
     */
    @Unique
    private void tidyfolders_editEntry(boolean confirmedAction) {
        minecraft.gui.setScreen(this);
    }

    /**
     * Moves the entries inside the selected folder to {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder}, deletes the selected non-world entry, updates the displayed entries, and sets the screen back to this.
     */
    @Unique
    private void tidyfolders_deleteEntry(boolean confirmedAction) {
        if (confirmedAction && list.getSelected() instanceof AbstractSingleplayerEntry nonWorld) {
            if (nonWorld instanceof SingleplayerFolderEntry folder) {
                for (AbstractSingleplayerEntry nonWorldEntry : folder.getNonWorldEntries()) {
                    nonWorldEntry.setParent(((WorldListWidgetAccessor) list).tidyfolders_getCurrentFolder());
                    ((WorldListWidgetAccessor) list).tidyfolders_getCurrentNonWorldEntries().add(nonWorldEntry);
                }
                for (WorldSelectionList.WorldListEntry worldEntry : folder.getWorldEntries()) {
                    ((WorldListWidgetAccessor) list).tidyfolders_getWorlds().put(worldEntry, ((WorldListWidgetAccessor) list).tidyfolders_getCurrentFolder());
                    ((WorldListWidgetAccessor) list).tidyfolders_getCurrentWorldEntries().add(worldEntry);
                }
                TidyFolders.sortWorldEntries(((WorldListWidgetAccessor) list).tidyfolders_getCurrentWorldEntries());
            }
            ((WorldListWidgetAccessor) list).tidyfolders_getCurrentNonWorldEntries().remove(nonWorld);
            list.setSelected(null);
            ((WorldListWidgetAccessor) list).tidyfolders_updateAndSave();
        }
        minecraft.gui.setScreen(this);
    }

    /**
     * Handles escape key and the screen buttons.
     * <p>
     * First, sets {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder} to its parent if there is one and prevents closing the screen if {@link com.mojang.blaze3d.platform.InputConstants#KEY_ESCAPE} is pressed.
     * Then, calls {@link Screen#keyPressed(int, int, int)}.
     */
    @Override
    public boolean keyPressed(KeyEvent event) {
        return event.isEscape() && !shouldCloseOnEsc() && ((WorldListWidgetAccessor) list).tidyfolders_setCurrentFolderToParent() || super.keyPressed(event);
    }

    /**
     * Updates the activation states of buttons. Called at the end of {@link #init()} and every time an entry is selected.
     */
    @Inject(method = "updateButtonStatus", at = @At("RETURN"))
    private void tidyfolders_updateButtonStates(LevelSummary summary, CallbackInfo ci) {
        WorldSelectionList.Entry selectedEntry = list.getSelected();
        if (selectedEntry instanceof WorldSelectionList.WorldListEntry) {
            tidyfolders$playWorldButton().setMessage(Component.translatable("selectWorld.select"));
        } else if (selectedEntry instanceof AbstractEntry<?, ?> abstractEntry) {
            abstractEntry.updateScreenButtonStates(tidyfolders$playWorldButton(), tidyfolders$editButton(), deleteButton, tidyfolders$recreateButton());
        }
        // Before 1.21.9 the buttons are updated during init, before the toolbar is added
        if (tidyfolders_toolbar != null) tidyfolders_toolbar.update();
        tidyfolders_buttonCancel.setMessage(((WorldListWidgetAccessor) list).tidyfolders_isRootFolder() ? CommonComponents.GUI_CANCEL : CommonComponents.GUI_BACK);
        if (!searchBox.getValue().isEmpty()) {
            // Folders found by search can only be opened: moving, editing and deleting work in the open folder
            for (WorldSelectionList.Entry entry : list.children()) {
                if (entry instanceof SingleplayerFolderEntry folder) {
                    folder.getButtonMoveInto().active = false;
                }
            }
            if (selectedEntry instanceof AbstractEntry<?, ?>) {
                tidyfolders$editButton().active = false;
                deleteButton.active = false;
            }
            return;
        }
        for (AbstractSingleplayerEntry nonWorldEntry : ((WorldListWidgetAccessor) list).tidyfolders_getCurrentNonWorldEntries()) {
            nonWorldEntry.updateButtonStates(selectedEntry);
        }
    }

    /**
     * Saves the folders and worlds when the screen is closed. Null check necessary as this screen is closed before the world list widget is set when there are no worlds.
     */
    @Inject(method = "removed", at = @At("HEAD"))
    private void tidyfolders_removed(CallbackInfo ci) {
        if (list != null) {
            ((WorldListWidgetAccessor) list).tidyfolders_saveFile();
        }
    }

    /**
     * Prevents closing resources if the new screen needs resources such as custom icons.
     */
    @WrapWithCondition(method = "removed", at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V"))
    private boolean tidyfolders_preventCloseOnRemoved(List<WorldSelectionList.Entry> entries, Consumer<WorldSelectionList.Entry> action) {
        return !(TidyFolders.REMOVED_NEW_SCREEN.get() instanceof AbstractEditEntryScreen);
    }

    /**
     * Prevents closing the screen if {@link com.mojang.blaze3d.platform.InputConstants#KEY_ESCAPE} is pressed and {@link io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin#tidyfolders_currentFolder currentFolder} is not the root folder
     *
     * @return whether the screen should close
     */
    @Override
    public boolean shouldCloseOnEsc() {
        return ((WorldListWidgetAccessor) list).tidyfolders_isRootFolder();
    }

    /**
     * Starts dragging a world, folder, section or separator by its name.
     */
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && list != null && tidyfolders_toolbar != null && searchBox.getValue().isEmpty()) {
            tidyfolders_drag.press(list, event.x(), event.y(),
                    entry -> entry instanceof WorldSelectionList.WorldListEntry || entry instanceof AbstractSingleplayerEntry,
                    SelectWorldScreenMixin::tidyfolders_label);
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return tidyfolders_drag.drag(event.x(), event.y()) || super.mouseDragged(event, dx, dy);
    }

    /**
     * Drops a dragged entry into a folder, or into the parent folder on the back button.
     */
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (list != null && tidyfolders_toolbar != null && tidyfolders_drag.release(list, event.x(), event.y(), SingleplayerFolderEntry.class::isInstance,
                (entry, folder) -> {
                    list.setSelected((WorldSelectionList.Entry) entry);
                    ((SingleplayerFolderEntry) folder).getButtonMoveInto().onPress(event);
                },
                tidyfolders_toolbar.isOverBack(event.x(), event.y()),
                entry -> {
                    list.setSelected((WorldSelectionList.Entry) entry);
                    tidyfolders_moveSelectedBack();
                })) {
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
        if (list != null) {
            tidyfolders_drag.draw(graphics, list, mouseX, mouseY, SingleplayerFolderEntry.class::isInstance);
        }
    }

    @Unique
    private static Component tidyfolders_label(ObjectSelectionList.Entry<?> entry) {
        return switch (entry) {
            case WorldSelectionList.WorldListEntry world -> Component.literal(((WorldSelectionListMixin.WorldEntryAccessor) world).getSummary().getLevelName());
            case AbstractEntry<?, ?> other -> Component.literal(other.getName());
            default -> Component.empty();
        };
    }
}
