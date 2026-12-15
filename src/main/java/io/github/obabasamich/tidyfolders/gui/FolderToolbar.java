package io.github.obabasamich.tidyfolders.gui;

import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.gui.screen.TidyFoldersOptionsScreen;
import io.github.obabasamich.tidyfolders.option.TidyFoldersOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * The folder buttons every screen gets, in the same places: back (←), move the selected entry out of the folder (←+),
 * new folder (+), edit folder (✎) and options. The screen says what they do through {@link Target}.
 */
public final class FolderToolbar {
    /**
     * What the buttons do on one screen.
     *
     * @param openParent          opens the parent folder, false in the root folder
     * @param closeScreen         leaves the screen, used by the back button in the root folder
     * @param isRoot              whether the root folder is open
     * @param canMoveSelectedBack whether something is selected that can be moved to the parent folder
     * @param moveSelectedBack    moves the selected entry to the parent folder
     * @param newFolder           asks for a new folder in the open folder
     * @param canEditSelected     whether a folder is selected
     * @param editSelected        opens the edit screen of the selected folder: name, color and icon
     * @param isSearching         folders can't be changed while searching, the list then shows every folder at once
     */
    public record Target(BooleanSupplier openParent, Runnable closeScreen, BooleanSupplier isRoot, BooleanSupplier canMoveSelectedBack, Runnable moveSelectedBack, Runnable newFolder, BooleanSupplier canEditSelected, Runnable editSelected, BooleanSupplier isSearching) {
    }

    private final Target target;
    private final Button back;
    private final Button moveBack;
    private final Button newFolder;
    private final Button edit;
    private final Button options;

    public FolderToolbar(Screen screen, Target target, Consumer<AbstractWidget> add) {
        this.target = target;
        back = Button.builder(Component.nullToEmpty("←"), unused -> {
            if (!target.openParent().getAsBoolean()) {
                target.closeScreen().run();
            }
        }).size(20, 20).build();
        moveBack = Button.builder(Component.nullToEmpty("←+"), unused -> {
            if (!target.isRoot().getAsBoolean() && target.canMoveSelectedBack().getAsBoolean()) {
                target.moveSelectedBack().run();
            }
        }).size(20, 20).tooltip(TidyFolders.MOVE_ENTRY_BACK_TOOLTIP).build();
        newFolder = Button.builder(Component.nullToEmpty("+"), unused -> target.newFolder().run()).size(20, 20).build();
        edit = Button.builder(Component.nullToEmpty("✎"), unused -> {
            if (target.canEditSelected().getAsBoolean()) {
                target.editSelected().run();
            }
        }).size(20, 20).tooltip(Tooltip.create(Component.translatable("tidyfolders:folder.edit"))).build();
        options = SpriteIconButton.builder(Component.translatable("tidyfolders:options.optionsButton"), unused -> Minecraft.getInstance().gui.setScreen(new TidyFoldersOptionsScreen(screen)), true)
                .size(20, 20)
                .sprite(new WidgetSprites(TidyFolders.OPTIONS_BUTTON_ENABLED, TidyFolders.OPTIONS_BUTTON_DISABLED, TidyFolders.OPTIONS_BUTTON_FOCUSED), 20, 20)
                .build();
        // Fixed ids let FancyMenu's layout editor tell the buttons apart and remember where they were dragged
        FancyMenuCompat.setId(back, "tidyfolders_back");
        FancyMenuCompat.setId(moveBack, "tidyfolders_move_back");
        FancyMenuCompat.setId(newFolder, "tidyfolders_new_folder");
        FancyMenuCompat.setId(edit, "tidyfolders_edit");
        FancyMenuCompat.setId(options, "tidyfolders_options");
        add.accept(back);
        add.accept(moveBack);
        add.accept(newFolder);
        add.accept(edit);
        add.accept(options);
        reposition();
    }

    /**
     * Puts the buttons where the options say. Called when the screen is laid out again.
     */
    public void reposition() {
        TidyFoldersOptions o = TidyFolders.getInstance().options;
        back.setPosition(o.backButtonX.get(), o.backButtonY.get());
        moveBack.setPosition(o.moveEntryBackButtonX.get(), o.moveEntryBackButtonY.get());
        newFolder.setPosition(o.getValue(o.newFolderButtonX), o.newFolderButtonY.get());
        edit.setPosition(o.getValue(o.editButtonX), o.editButtonY.get());
        options.setPosition(o.getValue(o.optionsButtonX), o.optionsButtonY.get());
    }

    /**
     * Whether a point is over the back button, where dragged entries go to the parent folder.
     */
    public boolean isOverBack(double x, double y) {
        return back.active && back.isMouseOver(x, y) && !target.isRoot().getAsBoolean();
    }

    /**
     * Updates which buttons can be pressed. Called whenever the selection or the folder changes.
     */
    public void update() {
        boolean notSearching = !target.isSearching().getAsBoolean();
        back.active = notSearching;
        moveBack.active = notSearching && !target.isRoot().getAsBoolean() && target.canMoveSelectedBack().getAsBoolean();
        newFolder.active = notSearching;
        edit.active = notSearching && target.canEditSelected().getAsBoolean();
    }
}
