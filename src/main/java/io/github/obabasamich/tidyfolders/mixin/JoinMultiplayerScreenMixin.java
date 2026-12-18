package io.github.obabasamich.tidyfolders.mixin;

import io.github.obabasamich.tidyfolders.gui.MultiplayerServerListWidgetAccessor;
import io.github.obabasamich.tidyfolders.compatibility.Compatibility;
import io.github.obabasamich.tidyfolders.gui.AbstractEntry;
import io.github.obabasamich.tidyfolders.gui.FolderToolbar;
import io.github.obabasamich.tidyfolders.gui.FolderDrag;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import com.mojang.blaze3d.platform.InputConstants;

import io.github.obabasamich.tidyfolders.gui.AbstractMultiplayerEntry;
import io.github.obabasamich.tidyfolders.gui.MultiplayerFolderEntry;
import io.github.obabasamich.tidyfolders.gui.screen.MultiplayerEditEntryScreen;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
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
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("JavadocReference")
@Mixin(JoinMultiplayerScreen.class)
public abstract class JoinMultiplayerScreenMixin extends Screen {
    // joinButton was selectButton before 26.3; aliases would not survive remapping on obfuscated versions
    //? if >=26.3 {
    @Shadow
    private Button joinButton;
    //?} else {
    /*@Shadow
    private Button selectButton;
    *///?}

    private Button tidyfolders$joinButton() {
        //? if >=26.3 {
        return joinButton;
        //?} else {
        /*return selectButton;
        *///?}
    }


    @Shadow
    @Final
    private Screen lastScreen;
    @Shadow
    protected ServerSelectionList serverSelectionList;

    @Shadow
    protected abstract void onSelectedChange();
    @Shadow
    private Button editButton;
    @Shadow
    private Button deleteButton;
    @Shadow
    private ServerData editingServer;

    /**
     * This is the vanilla cancel button because this is not saved in a vanilla field.
     */
    @Unique
    private Button tidyfolders_buttonCancel;
    /**
     * This button sets {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} to its parent folder if there is one, otherwise to the parent screen.
     */
    @Unique
    private FolderToolbar tidyfolders_toolbar;
    @Unique
    private final FolderDrag tidyfolders_drag = new FolderDrag();
    /**
     * The path of the {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder}.
     * <p>
     * Only used for display. In the form of '{@code folder > child folder}'. Empty in the root folder.
     */
    @Unique
    private StringWidget tidyfolders_pathWidget;
    /**
     * Searches servers and folders in every folder, like the world screen's search box.
     */
    @Unique
    private @Nullable EditBox tidyfolders_searchBox;
    /**
     * A folder entry to store the folder that is currently being created.
     */
    @Unique
    @Nullable
    private AbstractMultiplayerEntry tidyfolders_newEntry;
    /**
     * A field to mark whether multiplayer features should be prevented in this instance.
     * We mark the instance instead of check at the beginning of methods
     * because {@link #removed()} runs after essential sets the multiplayer tab to the new value,
     * and checking the tab would yield an incorrect result.
     */
    @Unique
    private boolean preventMultiplayerFeatures;

    protected JoinMultiplayerScreenMixin(Component title) {
        super(title);
    }

    /**
     * Adds the path of the {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} to the header of the screen.
     *
     * @see #tidyfolders_pathWidget pathWidget
     */
    //? if >=1.21.9 {
    @WrapOperation(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addTitleHeader(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/Font;)V"))
    private void tidyfolders_modifyHeader(HeaderAndFooterLayout layout, Component component, Font font, Operation<Void> original) {
        if (Compatibility.essential_preventMultiplayerFeatures()) {
            preventMultiplayerFeatures = true;
            return;
        }

        LinearLayout headerLayout = layout.addToHeader(LinearLayout.vertical().spacing(4));
        headerLayout.defaultCellSetting().alignHorizontallyCenter();
        if (tidyfolders_pathWidget == null) tidyfolders_pathWidget = new StringWidget(Component.empty(), font);
        headerLayout.addChild(tidyfolders_pathWidget);
        headerLayout.addChild(new StringWidget(component, font));
        // Same size and place as the world screen's search box; the text stays when the window is resized
        String search = tidyfolders_searchBox == null ? "" : tidyfolders_searchBox.getValue();
        tidyfolders_searchBox = new EditBox(font, 200, 20, Component.translatable("tidyfolders:server.search"));
        tidyfolders_searchBox.setHint(Component.translatable("tidyfolders:server.search").withStyle(ChatFormatting.DARK_GRAY));
        tidyfolders_searchBox.setValue(search);
        headerLayout.addChild(tidyfolders_searchBox);
        layout.setHeaderHeight(8 + 9 + 4 + 9 + 4 + 20 + 4);
    }
    //?} else {
    /*// Before 1.21.9 the screen has no header layout: the path goes above the title and the search box under it,
    // and the list starts lower to make room
    @Inject(method = "init", at = @At("HEAD"))
    private void tidyfolders_modifyHeader(CallbackInfo ci) {
        if (Compatibility.essential_preventMultiplayerFeatures()) {
            preventMultiplayerFeatures = true;
            return;
        }
        Component path = tidyfolders_pathWidget == null ? Component.empty() : tidyfolders_pathWidget.getMessage();
        tidyfolders_pathWidget = new StringWidget(0, 8, width, 9, path, font).alignCenter();
        String search = tidyfolders_searchBox == null ? "" : tidyfolders_searchBox.getValue();
        tidyfolders_searchBox = new EditBox(font, width / 2 - 100, 32, 200, 20, Component.translatable("tidyfolders:server.search"));
        tidyfolders_searchBox.setHint(Component.translatable("tidyfolders:server.search").withStyle(ChatFormatting.DARK_GRAY));
        tidyfolders_searchBox.setValue(search);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void tidyfolders_placeHeader(CallbackInfo ci) {
        if (preventMultiplayerFeatures) {
            return;
        }
        addRenderableWidget(tidyfolders_pathWidget);
        addRenderableWidget(tidyfolders_searchBox);
        serverSelectionList.setRectangle(width, height - 64 - 56, 0, 56);
        // A resize runs init again without making a new list, so the toolbar is added here every time
        tidyfolders_connect(serverSelectionList);
        tidyfolders_addToolbar(serverSelectionList);
    }
    *///?}

    /**
     * Loads and displays folders and servers from {@code organizable_servers.dat} and adds 'back', 'move entry back', 'new folder', and 'options' buttons to the screen.
     * <p>
     * The 'back' button sets {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} to its parent if there is one, otherwise to the parent screen.
     * The 'move entry back' button moves the selected entry to the parent folder.
     * The 'new folder' button opens a screen to create a new folder and stores it in {@link #tidyfolders_newEntry newFolder}.
     */
    @WrapOperation(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/multiplayer/ServerSelectionList;updateOnlineServers(Lnet/minecraft/client/multiplayer/ServerList;)V"))
    private void tidyfolders_loadFileAndAddButtons(ServerSelectionList serverListWidget, ServerList servers, Operation<Void> original) {
        if (Compatibility.essential_preventMultiplayerFeatures()) {
            preventMultiplayerFeatures = true;
            return;
        }

        tidyfolders_connect(serverListWidget);
        original.call(serverListWidget, servers);
        ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_loadFile();
        //? if >=1.21.9 {
        tidyfolders_addToolbar(serverListWidget);
        //?}
    }

    // Hands the path and search box to the list; the search box refilters the list as it is typed in
    @Unique
    private void tidyfolders_connect(ServerSelectionList serverListWidget) {
        ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_setPathWidget(tidyfolders_pathWidget);
        ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_setSearchBox(tidyfolders_searchBox);
        tidyfolders_searchBox.setResponder(unused -> {
            serverListWidget.setSelected(null);
            ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_refresh();
            onSelectedChange();
        });
    }

    @Unique
    private void tidyfolders_addToolbar(ServerSelectionList serverListWidget) {
        tidyfolders_toolbar = new FolderToolbar(this, new FolderToolbar.Target(
                () -> ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_setCurrentFolderToParent(),
                () -> minecraft.gui.setScreen(lastScreen),
                () -> ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_isRootFolder(),
                () -> tidyfolders_canMoveSelectedBack(serverListWidget),
                () -> tidyfolders_moveSelectedBack(serverListWidget),
                () -> minecraft.gui.setScreen(new MultiplayerEditEntryScreen(this, this::tidyfolders_addEntry, type -> tidyfolders_newEntry = type.multiplayerEntry((JoinMultiplayerScreen) (Object) this, ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_getCurrentFolder()))),
                () -> serverListWidget.getSelected() instanceof AbstractMultiplayerEntry,
                () -> {
                    if (serverListWidget.getSelected() instanceof AbstractMultiplayerEntry entry) {
                        minecraft.gui.setScreen(new MultiplayerEditEntryScreen(this, this::tidyfolders_editEntry, entry));
                    }
                },
                ((MultiplayerServerListWidgetAccessor) serverListWidget)::tidyfolders_isSearching), this::addRenderableWidget);
    }

    @Unique
    private static boolean tidyfolders_canMoveSelectedBack(ServerSelectionList list) {
        ServerSelectionList.Entry entry = list.getSelected();
        return entry != null && !(entry instanceof ServerSelectionList.LANHeader);
    }

    @Unique
    private static void tidyfolders_moveSelectedBack(ServerSelectionList list) {
        ServerSelectionList.Entry entry = list.getSelected();
        MultiplayerFolderEntry parentFolder = ((MultiplayerServerListWidgetAccessor) list).tidyfolders_getCurrentFolder().getParent();
        if (entry instanceof AbstractMultiplayerEntry nonServerEntry) {
            nonServerEntry.setParent(parentFolder);
        }
        parentFolder.getEntries().add(entry);
        ((MultiplayerServerListWidgetAccessor) list).tidyfolders_getCurrentEntries().remove(entry);
        ((MultiplayerServerListWidgetAccessor) list).tidyfolders_updateAndSave();
    }

    /**
     * Updates the positions of the added buttons according to the options. Called when the screen is reinitialized or resized.
     */
    // Before 1.21.9 a resize runs init again, which adds the toolbar
    //? if >=1.21.9 {
    @Inject(method = "repositionElements", at = @At(value = "RETURN"))
    private void tidyfolders_refreshWidgetPositions(CallbackInfo ci) {
        if (tidyfolders_toolbar != null) tidyfolders_toolbar.reposition();
    }
    //?}

    /**
     * Modifies the 'edit' button to work with folders.
     */
    @Definition(id = "builder", method = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;")
    @Definition(id = "translatable", method = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;")
    @Expression("builder(translatable('selectServer.edit'), ?)")
    @ModifyArg(method = "init", at = @At(value = "MIXINEXTRAS:EXPRESSION"))
    private Button.OnPress tidyfolders_modifyEditButton(Button.OnPress editAction) {
        return button -> {
            editAction.onPress(button);
            if (serverSelectionList.getSelected() instanceof AbstractMultiplayerEntry entry) {
                minecraft.gui.setScreen(new MultiplayerEditEntryScreen(this, this::tidyfolders_editEntry, entry));
            }
        };
    }

    /**
     * Modifies the 'delete' button to work with folders.
     */
    @Definition(id = "builder", method = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;")
    @Definition(id = "translatable", method = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;")
    @Expression("builder(translatable('selectServer.delete'), ?)")
    @ModifyArg(method = "init", at = @At(value = "MIXINEXTRAS:EXPRESSION"))
    private Button.OnPress tidyfolders_modifyDeleteButton(Button.OnPress deleteAction) {
        return button -> {
            deleteAction.onPress(button);
            if (serverSelectionList.getSelected() instanceof AbstractMultiplayerEntry entry) {
                boolean isFolder = entry instanceof MultiplayerFolderEntry;
                minecraft.gui.setScreen(new ConfirmScreen(this::tidyfolders_deleteEntry, Component.translatable("tidyfolders:entry.deleteEntryQuestion", entry.getType().text().getString()), Component.translatable(isFolder ? "tidyfolders:folder.deleteMultiplayerFolderWarning" : "tidyfolders:entry.deleteEntryWarning", entry.getName()), Component.translatable("selectServer.deleteButton"), CommonComponents.GUI_CANCEL));
            }
        };
    }

    /**
     * Saves the 'cancel' button instance in a field so its text can be changed.
     */
    @ModifyExpressionValue(method = "init", slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/network/chat/CommonComponents;GUI_BACK:Lnet/minecraft/network/chat/Component;", opcode = Opcodes.GETSTATIC)), at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/Button$Builder;build()Lnet/minecraft/client/gui/components/Button;", ordinal = 0))
    private Button tidyfolders_setCancelButton(Button buttonCancel) {
        return tidyfolders_buttonCancel = buttonCancel;
    }

    /**
     * Modifies the 'cancel' button to set {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} to its parent if there is one and prevent closing the screen.
     */
    @Definition(id = "builder", method = "Lnet/minecraft/client/gui/components/Button;builder(Lnet/minecraft/network/chat/Component;Lnet/minecraft/client/gui/components/Button$OnPress;)Lnet/minecraft/client/gui/components/Button$Builder;")
    @Definition(id = "GUI_BACK", field = "Lnet/minecraft/network/chat/CommonComponents;GUI_BACK:Lnet/minecraft/network/chat/Component;")
    @Expression("builder(GUI_BACK, ?)")
    @ModifyArg(method = "init", at = @At(value = "MIXINEXTRAS:EXPRESSION"))
    private Button.OnPress tidyfolders_modifyCancelButton(Button.OnPress cancelAction) {
        return button -> {
            if (!((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_setCurrentFolderToParent()) cancelAction.onPress(button);
        };
    }

    /**
     * Adds the non-server entry stored in {@link #tidyfolders_newEntry newEntry} to {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} and sets the screen back to this.
     */
    @Unique
    private void tidyfolders_addEntry(boolean confirmedAction) {
        if (confirmedAction) {
            ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_getCurrentEntries().add(tidyfolders_newEntry);
            ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_updateAndSave();
            serverSelectionList.setSelected(tidyfolders_newEntry);
            tidyfolders_newEntry = null;
        }
        minecraft.gui.setScreen(this);
    }

    /**
     * Sets the screen back to this after finishing editing the selected non-server entry.
     */
    @Unique
    private void tidyfolders_editEntry(boolean confirmedAction) {
        minecraft.gui.setScreen(this);
    }

    /**
     * Deletes the selected non-server entry, updates the displayed entries, and sets the screen back to this.
     */
    @Unique
    private void tidyfolders_deleteEntry(boolean confirmedAction) {
        if (confirmedAction) {
            ServerSelectionList.Entry nonServer = serverSelectionList.getSelected();
            if (nonServer instanceof MultiplayerFolderEntry folder) {
                for (ServerSelectionList.Entry entry : folder.getEntries()) {
                    if (entry instanceof AbstractMultiplayerEntry nonServerEntry) {
                        nonServerEntry.setParent(((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_getCurrentFolder());
                    }
                    ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_getCurrentEntries().add(entry);
                }
            }
            ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_getCurrentEntries().remove(nonServer);
            serverSelectionList.setSelected(null);
            ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_updateAndSave();
        }
        minecraft.gui.setScreen(this);
    }

    /**
     * Adds the server in {@link JoinMultiplayerScreen#editingServer selectedEntry} to {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder}.
     */
    @Inject(method = "addServerCallback", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/multiplayer/ServerSelectionList;updateOnlineServers(Lnet/minecraft/client/multiplayer/ServerList;)V", shift = At.Shift.AFTER))
    private void tidyfolders_addServer(boolean result, CallbackInfo ci) {
        ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_getCurrentEntries().add(ServerSelectionListMixin.ServerEntryAccessor.create(serverSelectionList, (JoinMultiplayerScreen) (Object) this, editingServer));
        ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_updateAndSave();
    }

    /**
     * Edits the selected server to match {@link JoinMultiplayerScreen#editingServer selectedEntry} in {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder}.
     */
    @Inject(method = "editServerCallback", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/multiplayer/ServerSelectionList;updateOnlineServers(Lnet/minecraft/client/multiplayer/ServerList;)V"))
    private void tidyfolders_editServer(boolean result, CallbackInfo ci) {
        ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_getCurrentEntries().set(((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_getCurrentEntries().indexOf(serverSelectionList.getSelected()), ServerSelectionListMixin.ServerEntryAccessor.create(serverSelectionList, (JoinMultiplayerScreen) (Object) this, editingServer));
        ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_updateAndSave();
    }

    /**
     * Removes the selected server from {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder}.
     */
    @Inject(method = "deleteCallback", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/multiplayer/ServerSelectionList;setSelected(Lnet/minecraft/client/gui/screens/multiplayer/ServerSelectionList$Entry;)V"))
    private void tidyfolders_removeServer(boolean result, CallbackInfo ci) {
        ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_getCurrentEntries().remove(serverSelectionList.getSelected());
        ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_updateAndSave();
    }

    /**
     * Opens the selected entry if it is a folder.
     */
    @Inject(method = "join", at = @At(value = "RETURN"))
    private void tidyfolders_openFolder(CallbackInfo ci) {
        if (serverSelectionList.getSelected() instanceof AbstractMultiplayerEntry entry) {
            entry.entrySelectionConfirmed(serverSelectionList);
        }
    }

    /**
     * Sets {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} to its parent if there is one and prevents closing the screen if {@link com.mojang.blaze3d.platform.InputConstants#KEY_ESCAPE} is pressed.
     */
    @Inject(method = "keyPressed", at = @At(value = "HEAD"), cancellable = true)
    private void tidyfolders_keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (event.isEscape() && !shouldCloseOnEsc() && ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_setCurrentFolderToParent() && !Compatibility.essential_preventMultiplayerFeatures()) {
            cir.setReturnValue(true);
        }
    }

    /**
     * Updates the activation states of buttons. Called at the end of {@link #init()} and every time an entry is selected.
     */
    @Inject(method = "onSelectedChange", at = @At(value = "RETURN"))
    private void tidyfolders_updateButtonActivationStates(CallbackInfo ci) {
        if (preventMultiplayerFeatures) {
            return;
        }
        ServerSelectionList.Entry selectedEntry = serverSelectionList.getSelected();
        if (selectedEntry instanceof ServerSelectionList.OnlineServerEntry) {
            tidyfolders$joinButton().setMessage(Component.translatable("selectServer.select"));
        } else if (selectedEntry instanceof AbstractEntry<?, ?> abstractEntry) {
            abstractEntry.updateScreenButtonStates(tidyfolders$joinButton(), editButton, deleteButton, null);
        }
        tidyfolders_buttonCancel.setMessage(((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_isRootFolder() ? CommonComponents.GUI_CANCEL : CommonComponents.GUI_BACK);
        // Before 1.21.9 the buttons are updated during init, before the toolbar is added
        if (tidyfolders_toolbar != null) tidyfolders_toolbar.update();
        if (((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_isSearching()) {
            // Folders found by search can only be opened: moving, editing and deleting work in the open folder
            for (ServerSelectionList.Entry entry : serverSelectionList.children()) {
                if (entry instanceof MultiplayerFolderEntry folderEntry) {
                    folderEntry.getButtonMoveInto().active = false;
                }
            }
            if (selectedEntry instanceof AbstractEntry<?, ?>) {
                editButton.active = false;
                deleteButton.active = false;
            }
            return;
        }
        for (ServerSelectionList.Entry entry : ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_getCurrentEntries()) {
            if (entry instanceof MultiplayerFolderEntry folderEntry) {
                folderEntry.updateButtonStates(selectedEntry);
            }
        }
    }

    /**
     * Saves the folders and servers when the screen is closed.
     */
    @Inject(method = "removed", at = @At("HEAD"))
    private void tidyfolders_removed(CallbackInfo ci) {
        if (preventMultiplayerFeatures) {
            return;
        }
        ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_saveFile();
    }

    /**
     * Prevents closing the screen if {@link com.mojang.blaze3d.platform.InputConstants#KEY_ESCAPE} is pressed and {@link io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin#tidyfolders_currentFolder currentFolder} is not the root folder
     *
     * @return whether the screen should close
     */
    @Override
    public boolean shouldCloseOnEsc() {
        return ((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_isRootFolder();
    }

    /**
     * Starts dragging a server, folder, section or separator by its name.
     */
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && !preventMultiplayerFeatures && tidyfolders_toolbar != null && !((MultiplayerServerListWidgetAccessor) serverSelectionList).tidyfolders_isSearching()) {
            tidyfolders_drag.press(serverSelectionList, event.x(), event.y(),
                    entry -> entry instanceof ServerSelectionList.OnlineServerEntry || entry instanceof AbstractMultiplayerEntry,
                    entry -> switch (entry) {
                        case ServerSelectionList.OnlineServerEntry server -> Component.literal(server.getServerData().name);
                        case AbstractEntry<?, ?> other -> Component.literal(other.getName());
                        default -> Component.empty();
                    });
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
        if (tidyfolders_toolbar != null && tidyfolders_drag.release(serverSelectionList, event.x(), event.y(), MultiplayerFolderEntry.class::isInstance,
                (entry, folder) -> {
                    serverSelectionList.setSelected((ServerSelectionList.Entry) entry);
                    ((MultiplayerFolderEntry) folder).getButtonMoveInto().onPress(event);
                },
                tidyfolders_toolbar.isOverBack(event.x(), event.y()),
                entry -> {
                    serverSelectionList.setSelected((ServerSelectionList.Entry) entry);
                    tidyfolders_moveSelectedBack(serverSelectionList);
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
        if (serverSelectionList != null) {
            tidyfolders_drag.draw(graphics, serverSelectionList, mouseX, mouseY, MultiplayerFolderEntry.class::isInstance);
        }
    }
}
