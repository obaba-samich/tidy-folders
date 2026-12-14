package io.github.obabasamich.tidyfolders.gui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.gui.FolderColor;
import io.github.obabasamich.tidyfolders.gui.IconPicker;
import io.github.obabasamich.tidyfolders.mixin.pack.PackSelectionScreenAccessor;
import io.github.obabasamich.tidyfolders.pack.PackFolderMeta;
import io.github.obabasamich.tidyfolders.pack.PackFolders;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Creates or edits a resource pack folder: name, color and icon, laid out like the edit screen of the world and server
 * folders, plus deleting the folder. The changes go to the real folder and its folder.json when Done is pressed.
 */
public class PackFolderEditScreen extends Screen {
    private static final SystemToast.SystemToastId FOLDER_FAILED = new SystemToast.SystemToastId();
    private static final Component FOLDER = Component.translatable("tidyfolders:folder.folder");
    private final PackSelectionScreen parent;
    /**
     * The folder being edited, or null for a new folder in {@link #parentFolder}.
     */
    private final @Nullable String folder;
    private final String parentFolder;
    private HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 60);
    private EditBox nameField;
    private Button doneButton;
    private String name;
    private int color;
    private @Nullable Path pickedIcon;
    private boolean iconCleared;

    private PackFolderEditScreen(PackSelectionScreen parent, @Nullable String folder, String parentFolder) {
        super(Component.translatable(folder == null ? "tidyfolders:entry.new" : "tidyfolders:entry.edit", FOLDER));
        this.parent = parent;
        this.folder = folder;
        this.parentFolder = parentFolder;
        this.name = folder == null ? Component.translatable("tidyfolders:entry.new", FOLDER).getString() : folder.substring(folder.lastIndexOf('/') + 1);
        this.color = folder == null ? FolderColor.NONE : PackFolderMeta.color(packDir().resolve(folder));
    }

    public static PackFolderEditScreen create(PackSelectionScreen parent, String parentFolder) {
        return new PackFolderEditScreen(parent, null, parentFolder);
    }

    public static PackFolderEditScreen edit(PackSelectionScreen parent, String folder) {
        return new PackFolderEditScreen(parent, folder, PackFolders.parent(folder));
    }

    private Path packDir() {
        return ((PackSelectionScreenAccessor) parent).tidyfolders$getPackDir();
    }

    @Override
    protected void init() {
        layout = new HeaderAndFooterLayout(this, 33, 60);
        layout.addTitleHeader(getTitle(), font);
        LinearLayout content = layout.addToContents(LinearLayout.vertical().spacing(12));
        Component label = Component.translatable("tidyfolders:entry.enterName", FOLDER).withColor(0xFFA0A0A0);
        nameField = new EditBox(font, 200, 20, label);
        nameField.setMaxLength(128);
        nameField.setValue(name);
        nameField.setResponder(text -> {
            name = text;
            doneButton.active = PackFolders.isValidName(text);
        });
        content.addChild(CommonLayouts.labeledElement(font, nameField, label));
        content.addChild(FolderColor.button(() -> color, newColor -> color = newColor, 200));
        LinearLayout iconLayout = content.addChild(LinearLayout.horizontal().spacing(4));
        iconLayout.addChild(Button.builder(Component.translatable("tidyfolders:entry.icon.select"), unused -> IconPicker.pick(path -> {
            pickedIcon = path;
            iconCleared = false;
            IconPicker.toast("tidyfolders:entry.icon.selectSuccess");
        })).width(98).build());
        iconLayout.addChild(Button.builder(Component.translatable("tidyfolders:entry.icon.delete"), unused -> {
            pickedIcon = null;
            iconCleared = true;
        }).width(98).build());
        if (folder != null) {
            content.addChild(Button.builder(Component.translatable("tidyfolders:pack.deleteFolder"), unused -> minecraft.gui.setScreen(new ConfirmScreen(this::delete,
                    Component.translatable("tidyfolders:entry.deleteEntryQuestion", FOLDER),
                    Component.translatable("tidyfolders:pack.deleteFolderWarning", name),
                    Component.translatable("selectWorld.deleteButton"), CommonComponents.GUI_CANCEL))).width(200).build());
        }
        LinearLayout footer = layout.addToFooter(LinearLayout.vertical().spacing(4));
        doneButton = footer.addChild(Button.builder(CommonComponents.GUI_DONE, unused -> done()).width(200).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, unused -> onClose()).width(200).build());
        doneButton.active = PackFolders.isValidName(name);
        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
        setInitialFocus(nameField);
    }

    private void done() {
        String target = PackFolders.join(parentFolder, name.strip());
        boolean ok;
        if (folder == null) {
            ok = PackFolders.createFolder(packDir().resolve(parentFolder), name);
        } else {
            ok = target.equals(folder) || PackFolders.rename(parent, folder, name);
            if (!ok) {
                target = folder;
            }
        }
        if (!ok) {
            failed();
        }
        Path dir = packDir().resolve(target);
        if (Files.isDirectory(dir)) {
            try {
                PackFolderMeta.setColor(dir, color);
                if (pickedIcon != null) {
                    PackFolderMeta.setIcon(dir, pickedIcon);
                } else if (iconCleared) {
                    PackFolderMeta.clearIcon(dir);
                }
            } catch (IOException e) {
                TidyFolders.LOGGER.warn("Failed to save pack folder {}", dir, e);
                failed();
            }
        }
        onClose();
    }

    private void delete(boolean confirmed) {
        if (confirmed && folder != null) {
            if (!PackFolders.deleteFolder(parent, folder)) {
                failed();
            }
        }
        onClose();
    }

    private void failed() {
        minecraft.gui.toastManager().addToast(new SystemToast(FOLDER_FAILED, Component.translatable("tidyfolders:pack.folderFailed"), Component.literal(name)));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (doneButton.active && getFocused() == nameField && (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)) {
            done();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    /**
     * Goes back to the pack screen and reloads it, since returning to a screen doesn't list its packs again.
     */
    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
        ((PackSelectionScreenAccessor) parent).tidyfolders$reload();
    }
}
