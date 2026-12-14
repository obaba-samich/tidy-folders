package io.github.obabasamich.tidyfolders.gui;

import io.github.obabasamich.tidyfolders.TidyFolders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * The one look of a folder row, shared by the world, server and resource pack screens:
 * the folder icon (or the folder's own icon), the hover overlay with the open arrow, the name and the item count.
 */
public final class FolderStyle {
    public static final int ICON_SIZE = 32;
    public static final int HOVER_COLOR = 0xA0909090;
    public static final int NAME_COLOR = 0xFFFFFFFF;
    public static final int INFO_COLOR = 0xFF808080;
    public static final Identifier FOLDER_SPRITE = Identifier.fromNamespaceAndPath(TidyFolders.MOD_ID, "folder/folder");
    /**
     * A light grey copy of the folder icon, tinted with the folder's color.
     */
    public static final Identifier FOLDER_TINT_SPRITE = Identifier.fromNamespaceAndPath(TidyFolders.MOD_ID, "folder/folder_tint");
    public static final Identifier OPEN_SPRITE = Identifier.withDefaultNamespace("server_list/join");
    public static final Identifier OPEN_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("server_list/join_highlighted");

    private FolderStyle() {
    }

    /**
     * Draws the folder's own icon if it has one, otherwise the shared folder icon in the folder's color.
     *
     * @param color 0xRRGGBB, or {@link FolderColor#NONE} for the plain folder icon
     */
    public static void icon(GuiGraphicsExtractor graphics, @Nullable Identifier customIcon, int color, int x, int y, int size) {
        if (customIcon != null) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, customIcon, x, y, 0, 0, size, size, size, size, size, size);
        } else if (color != FolderColor.NONE) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FOLDER_TINT_SPRITE, x, y, size, size, 0xFF000000 | color);
        } else {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FOLDER_SPRITE, x, y, size, size);
        }
    }

    /**
     * Draws the hover overlay and the open arrow over the icon, highlighted when the mouse is over the right half.
     */
    public static void hover(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
        graphics.fill(x, y, x + ICON_SIZE, y + ICON_SIZE, HOVER_COLOR);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, overOpen(mouseX - x, mouseY - y) ? OPEN_HIGHLIGHTED_SPRITE : OPEN_SPRITE, x, y, ICON_SIZE, ICON_SIZE);
    }

    /**
     * Whether a point relative to the icon is over the open arrow, the right half of the icon.
     */
    public static boolean overOpen(int relX, int relY) {
        return relX >= ICON_SIZE / 2 && relX < ICON_SIZE && relY >= 0 && relY < ICON_SIZE;
    }

    /**
     * Draws the name and the item count next to the icon, with the details as a tooltip on the count.
     */
    public static void text(GuiGraphicsExtractor graphics, String name, Component count, List<Component> details, int x, int y, int mouseX, int mouseY) {
        Font font = Minecraft.getInstance().font;
        int textX = x + ICON_SIZE + 3;
        graphics.text(font, name, textX, y + 1, NAME_COLOR);
        graphics.text(font, count, textX, y + 12, INFO_COLOR);
        if (!details.isEmpty() && mouseX >= textX && mouseX < textX + font.width(count) && mouseY >= y + 12 && mouseY < y + 12 + font.lineHeight) {
            graphics.setComponentTooltipForNextFrame(font, details, mouseX, mouseY);
        }
    }

    /**
     * The tooltip line with everything inside a folder, nested folders included.
     */
    public static Component total(int items) {
        return Component.translatable("tidyfolders:folder.total", items).withColor(INFO_COLOR);
    }

    /**
     * The item count line, like "3 items": what is directly inside the folder, folders included.
     */
    public static Component count(int items) {
        return Component.translatable(items == 1 ? "tidyfolders:folder.item" : "tidyfolders:folder.items", items);
    }

    /**
     * The path shown above a list, like "Survival > Old", empty at the root.
     */
    public static Component path(List<String> folders) {
        return Component.literal(String.join(" > ", folders)).withColor(0xFFA0A0A0);
    }
}
