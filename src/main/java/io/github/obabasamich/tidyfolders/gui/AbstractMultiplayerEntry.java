package io.github.obabasamich.tidyfolders.gui;

import io.github.obabasamich.tidyfolders.gui.IconPixels;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.api.EntryType;
import io.github.obabasamich.tidyfolders.mixin.accessor.JoinMultiplayerScreenAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public abstract class AbstractMultiplayerEntry extends ServerSelectionList.Entry implements AbstractEntry<ServerSelectionList, ServerSelectionList.Entry> {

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

    @NotNull
    protected final JoinMultiplayerScreen screen;
    /**
     * The parent of this folder.
     */
    @Nullable
    protected MultiplayerFolderEntry parent;
    @NotNull
    protected final EntryType type;
    @NotNull
    protected String name;
    @NotNull
    private final FaviconTexture customIconTexture;
    private int color = FolderColor.NONE;

    /**
     * Creates a new entry with the default name.
     *
     * @param screen the screen this entry is on
     * @param parent the parent folder of this entry
     * @param type   the type of this entry
     */
    public AbstractMultiplayerEntry(@NotNull JoinMultiplayerScreen screen, @Nullable MultiplayerFolderEntry parent, @NotNull EntryType type) {
        this(screen, parent, type, I18n.get("tidyfolders:entry.new", type.text().getString()), null);
    }

    /**
     * Creates a new entry with the specified name.
     *
     * @param screen the screen this entry is on
     * @param parent the parent folder of this entry
     * @param type   the type of this entry
     * @param name   the name of this entry
     */
    public AbstractMultiplayerEntry(@NotNull JoinMultiplayerScreen screen, @Nullable MultiplayerFolderEntry parent, @NotNull EntryType type, @NotNull String name, @Nullable NativeImage customIconImage) {
        this.screen = screen;
        this.parent = parent;
        this.type = type;
        this.name = name;
        this.customIconTexture = TidyFolders.uploadCustomIcon(this, customIconImage);
    }

    public @Nullable MultiplayerFolderEntry getParent() {
        return parent;
    }

    public void setParent(@Nullable MultiplayerFolderEntry parent) {
        this.parent = parent;
    }

    @Override
    public @NotNull EntryType getType() {
        return type;
    }

    //? if >=1.21.9 {
    @Override
    //?}
    public boolean matches(@NotNull ServerSelectionList.Entry entry) {
        return entry instanceof AbstractMultiplayerEntry other && other.getType() == getType();
    }

    //? if >=1.21.9 {
    @Override
    //?}
    public void join() {
        entrySelectionConfirmed(((JoinMultiplayerScreenAccessor) screen).getServerSelectionList());
    }

    @Override
    public @NotNull String getName() {
        return name;
    }

    @Override
    public void setName(@NotNull String name) {
        this.name = name;
    }

    @Override
    public int getColor() {
        return color;
    }

    @Override
    public void setColor(int color) {
        this.color = color;
    }

    @Override
    public @NotNull FaviconTexture getCustomIconTexture() {
        return customIconTexture;
    }

    @Override
    public Optional<Identifier> getCustomIcon() {
        return ((IconPixels) customIconTexture).tidyfolders$pixels() != null ? Optional.of(customIconTexture.textureLocation()) : Optional.empty();
    }

    @Override
    // 26.4 passes only the graphics, which knows the mouse and frame time
    //? if >=26.4 {
    /*public final void extractContent(GuiGraphicsExtractor graphics, boolean hovered) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTicks = graphics.partialTicks();
    *///?} else if >=1.21.9 {
    public final void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTicks) {
    //?} else {
    /*public final void render(GuiGraphicsExtractor graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTicks) { tfContentX = left; tfContentY = top; tfContentWidth = width; tfContentHeight = height;
    *///?}
        draw(graphics, ((JoinMultiplayerScreenAccessor) screen).getServerSelectionList().children().indexOf(this), getContentY(), getContentX(), mouseX, mouseY, hovered, partialTicks, name, ((MultiplayerServerListWidgetAccessor) ((JoinMultiplayerScreenAccessor) screen).getServerSelectionList()).tidyfolders_getCurrentEntries().size());
    }

    /**
     * Handles key presses for this folder.
     * <p>
     * The folder is shifted down or up if {@link InputConstants#KEY_LSHIFT} and {@link InputConstants#KEY_DOWN} or {@link InputConstants#KEY_UP} are pressed, and it is valid to shift.
     *
     * @return whether the key press has been consumed (prevents further processing or not)
     * @see ServerSelectionList.OnlineServerEntry#keyPressed(KeyEvent)
     */
    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.isSelection()) {
            join();
            return true;
        }

        if (event.hasShiftDown()) {
            ServerSelectionList serverListWidget = ((JoinMultiplayerScreenAccessor) screen).getServerSelectionList();
            int i = ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_getCurrentEntries().indexOf(this);
            if (i == -1) {
                return true;
            }
            if (event.isDown() && i < ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_getCurrentEntries().size() - 1 || event.isUp() && i > 0) {
                swapEntries(i, event.isDown() ? i + 1 : i - 1);
                return true;
            }
        }
        return super.keyPressed(event);
    }

    /**
     * Handles mouse clicks for this folder.
     * <p>
     * Checks for click on the open and swap buttons, and handles double-clicking.
     *
     * @see ServerSelectionList.OnlineServerEntry#mouseClicked(MouseButtonEvent, boolean)
     */
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        ServerSelectionList serverListWidget = ((JoinMultiplayerScreenAccessor) screen).getServerSelectionList();
        int relX = (int) event.x() - getContentX();
        int relY = (int) event.y() - getContentY();
        if (mouseOverRightHalf(relX, relY, 32)) {
            serverListWidget.setSelected(this);
            join();
            return true;
        }
        int i = ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_getCurrentEntries().indexOf(this);
        if (i > 0 && mouseOverTopLeftQuarter(relX, relY, 32)) {
            swapEntries(i, i - 1);
            return true;
        }
        if (i < ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_getCurrentEntries().size() - 1 && mouseOverBottomLeftQuarter(relX, relY, 32)) {
            swapEntries(i, i + 1);
            return true;
        }

        serverListWidget.setSelected(this);
        if (doubleClick) {
            join();
        }
        return super.mouseClicked(event, doubleClick);
    }

    /**
     * Swaps the entries at {@code i} and {@code j} and updates and saves the entries.
     *
     * @param i the index of the selected entry
     * @param j the index of the entry to swap with
     * @see io.github.obabasamich.tidyfolders.gui.MultiplayerServerListWidgetAccessor#tidyfolders_swapEntries(int, int) swapEntries(int, int)
     */
    private void swapEntries(int i, int j) {
        ((MultiplayerServerListWidgetAccessor) ((JoinMultiplayerScreenAccessor) screen).getServerSelectionList()).tidyfolders_swapEntries(i, j);
    }

    @Override
    public @NotNull Component getNarration() {
        return Component.translatable("narrator.select", name);
    }

    @Override
    public void close() {
        //? if >=1.21.9 {
        if (!customIconTexture.isClosed()) {
            customIconTexture.close();
        }
        //?} else {
        /*customIconTexture.close();
        *///?}
    }
}
