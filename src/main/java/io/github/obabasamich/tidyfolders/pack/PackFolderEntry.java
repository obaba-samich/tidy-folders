package io.github.obabasamich.tidyfolders.pack;

import io.github.obabasamich.tidyfolders.gui.Draw;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.gui.FolderStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A folder of resource packs in the available pack list. It looks and works like the folders of the world and server
 * screens: click the arrow or double-click to open, "+" moves the selected pack in. Shift-clicking the icon selects or
 * deselects every pack inside, from Organize.
 */
public class PackFolderEntry extends TransferableSelectionList.Entry {

    // Before 1.21.9 entries are told where they are each time they are drawn
    //? if <1.21.9 {
    /*protected int tfContentX, tfContentY, tfContentWidth, tfContentHeight;

    public int getContentX() {
        return tfContentX;
    }

    public int getContentY() {
        return tfContentY;
    }

    public int getContentRight() {
        return tfContentX + tfContentWidth;
    }

    public int getContentHeight() {
        return tfContentHeight;
    }
    *///?}

    private static final Identifier SELECT_ALL_SPRITE = Identifier.fromNamespaceAndPath(TidyFolders.MOD_ID, "folder/select_all");
    private static final Identifier SELECT_ALL_HIGHLIGHTED_SPRITE = Identifier.fromNamespaceAndPath(TidyFolders.MOD_ID, "folder/select_all_highlighted");
    private static final Identifier DESELECT_ALL_SPRITE = Identifier.fromNamespaceAndPath(TidyFolders.MOD_ID, "folder/deselect_all");
    private static final Identifier DESELECT_ALL_HIGHLIGHTED_SPRITE = Identifier.fromNamespaceAndPath(TidyFolders.MOD_ID, "folder/deselect_all_highlighted");
    private static final Component SELECT_ALL_HINT = Component.translatable("tidyfolders:pack.selectAll");
    private static final Component DESELECT_ALL_HINT = Component.translatable("tidyfolders:pack.deselectAll");

    private final TransferableSelectionList list;
    private final PackSelectionScreen screen;
    private final String folder;
    private final String name;
    private final @Nullable Identifier icon;
    private final int color;
    // Every pack below the folder, selected or not
    private final List<PackSelectionModel.Entry> packs;
    private final int folders;
    private final Button moveInto;

    public PackFolderEntry(TransferableSelectionList list, PackSelectionScreen screen, String folder, String name, @Nullable Identifier icon, int color, List<PackSelectionModel.Entry> packs, int folders) {
        //? if >=1.21.9 {
        list.super();
        //?} else {
        /*super(Minecraft.getInstance(), list, new io.github.obabasamich.tidyfolders.compat.FolderPack(Component.literal(name)));
        *///?}
        this.list = list;
        this.screen = screen;
        this.folder = folder;
        this.name = name;
        this.icon = icon;
        this.color = color;
        this.packs = List.copyOf(packs);
        this.folders = folders;
        this.moveInto = Button.builder(Component.nullToEmpty("+"), unused -> PackFolders.moveSelected(screen, folder))
                .width(20).tooltip(TidyFolders.MOVE_ENTRY_INTO_TOOLTIP).build();
    }

    /**
     * The path of this folder inside the pack directory, like "Faithful/Old".
     */
    public String getFolder() {
        return folder;
    }

    public String getName() {
        return name;
    }

    /**
     * The "+" button that moves the selected pack into this folder, like {@code AbstractFolderEntry#getButtonMoveInto}.
     */
    public Button getButtonMoveInto() {
        return moveInto;
    }

    // Selects the folder while some of its packs can still be selected, deselects it after that
    private boolean selects() {
        return PackFolders.canSelectAny(this.packs);
    }

    private static boolean isOverIcon(int relX, int relY) {
        return relX >= 0 && relX < FolderStyle.ICON_SIZE && relY >= 0 && relY < FolderStyle.ICON_SIZE;
    }

    @Override
    // 26.4 passes only the graphics, which knows the mouse and frame time
    //? if >=26.4 {
    /*public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTicks = graphics.partialTicks();
    *///?} else if >=1.21.9 {
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTicks) {
    //?} else {
    /*public void render(GuiGraphicsExtractor graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTicks) { tfContentX = left; tfContentY = top; tfContentWidth = width; tfContentHeight = height;
    *///?}
        int x = getContentX();
        int y = getContentY();
        // Like the other screens: the count is what is directly inside, the tooltip adds everything below
        long direct = packs.stream().filter(pack -> PackFolders.folderOf(pack).equals(folder)).count();
        List<Component> details = new ArrayList<>();
        if (direct > 0) {
            details.add(Component.translatable("tidyfolders:entry.packs", direct));
        }
        if (folders > 0) {
            details.add(Component.translatable("tidyfolders:entry.folders", folders));
        }
        if (packs.size() != direct) {
            details.add(FolderStyle.total(packs.size()));
        }
        FolderStyle.text(graphics, name, FolderStyle.count((int) direct + folders), details, x, y, mouseX, mouseY);
        FolderStyle.icon(graphics, icon, color, x, y, FolderStyle.ICON_SIZE);
        if (hovered || list.getSelected() == this && list.isFocused()) {
            if (Minecraft.getInstance().hasShiftDown() && !packs.isEmpty()) {
                boolean overIcon = isOverIcon(mouseX - x, mouseY - y);
                graphics.fill(x, y, x + FolderStyle.ICON_SIZE, y + FolderStyle.ICON_SIZE, FolderStyle.HOVER_COLOR);
                Identifier sprite = selects() ? (overIcon ? SELECT_ALL_HIGHLIGHTED_SPRITE : SELECT_ALL_SPRITE) : (overIcon ? DESELECT_ALL_HIGHLIGHTED_SPRITE : DESELECT_ALL_SPRITE);
                Draw.sprite(graphics, sprite, x, y, FolderStyle.ICON_SIZE, FolderStyle.ICON_SIZE);
                if (overIcon) {
                    Draw.tooltip(graphics, selects() ? SELECT_ALL_HINT : DESELECT_ALL_HINT, mouseX, mouseY);
                }
            } else {
                FolderStyle.hover(graphics, x, y, mouseX, mouseY);
            }
        }
        moveInto.active = list.getSelected() != this && PackFolders.selectedFile(screen) != null;
        moveInto.setPosition(getContentRight() - moveInto.getWidth() - 2, y + 6);
        // 26.4 passes only the graphics, which knows the mouse and frame time
        //? if >=26.4 {
        /*moveInto.extractRenderState(graphics);
        *///?} else {
        moveInto.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        //?}
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (moveInto.mouseClicked(event, doubleClick)) {
            return true;
        }
        int relX = (int) event.x() - getContentX();
        int relY = (int) event.y() - getContentY();
        if (event.hasShiftDown() && isOverIcon(relX, relY) && !packs.isEmpty()) {
            if (selects()) {
                PackFolders.selectAll(packs);
            } else {
                PackFolders.deselectAll(packs);
            }
            return true;
        }
        if (FolderStyle.overOpen(relX, relY) || doubleClick) {
            PackFolders.open(screen, folder);
            return true;
        }
        list.setSelected(this);
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isConfirmation()) {
            PackFolders.open(screen, folder);
            return true;
        }
        return super.keyPressed(event);
    }

    // Opening, moving or selecting rebuilds the list, so this entry is gone afterwards
    //? if >=1.21.9 {
    @Override
    public boolean shouldTakeFocusAfterInteraction() {
        return false;
    }
    //?} else {
    /*// Enter on a selected row: vanilla would select the pack, a folder opens instead
    @Override
    public void keyboardSelection() {
        PackFolders.open(screen, folder);
    }
    *///?}

    @Override
    public Component getNarration() {
        return Component.translatable("narrator.select", name);
    }

    @Override
    public String getPackId() {
        return "";
    }
}
