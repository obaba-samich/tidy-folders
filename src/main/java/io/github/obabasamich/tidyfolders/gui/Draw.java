package io.github.obabasamich.tidyfolders.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
//? if >=1.21.6 {
import net.minecraft.client.renderer.RenderPipelines;
//?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?}

import java.util.List;

/**
 * Texture and tooltip drawing, whose calls changed shape in 1.21.2 and 1.21.6; everything else draws through here.
 */
public final class Draw {
    private Draw() {
    }

    /** A region of a texture, unscaled. */
    public static void texture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        //? if >=1.21.6 {
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        //?} else if >=1.21.2 {
        /*graphics.blit(RenderType::guiTextured, texture, x, y, u, v, width, height, textureWidth, textureHeight);
        *///?} else {
        /*graphics.blit(texture, x, y, u, v, width, height, textureWidth, textureHeight);
        *///?}
    }

    public static void sprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height) {
        //? if >=1.21.6 {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height);
        //?} else if >=1.21.2 {
        /*graphics.blitSprite(RenderType::guiTextured, sprite, x, y, width, height);
        *///?} else {
        /*graphics.blitSprite(sprite, x, y, width, height);
        *///?}
    }

    /** A sprite tinted with an ARGB color. */
    public static void sprite(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width, int height, int color) {
        //? if >=1.21.6 {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, width, height, color);
        //?} else if >=1.21.2 {
        /*graphics.blitSprite(RenderType::guiTextured, sprite, x, y, width, height, color);
        *///?} else {
        /*graphics.setColor((color >> 16 & 0xFF) / 255F, (color >> 8 & 0xFF) / 255F, (color & 0xFF) / 255F, (color >>> 24) / 255F);
        graphics.blitSprite(sprite, x, y, width, height);
        graphics.setColor(1, 1, 1, 1);
        *///?}
    }

    /** A tooltip at the mouse, drawn over everything. */
    public static void tooltip(GuiGraphicsExtractor graphics, Component text, int mouseX, int mouseY) {
        //? if >=1.21.6 {
        graphics.setTooltipForNextFrame(text, mouseX, mouseY);
        //?} else {
        /*graphics.renderTooltip(Minecraft.getInstance().font, text, mouseX, mouseY);
        *///?}
    }

    /** A tooltip of several lines at the mouse, drawn over everything. */
    public static void tooltip(GuiGraphicsExtractor graphics, List<Component> lines, int mouseX, int mouseY) {
        //? if >=1.21.6 {
        graphics.setComponentTooltipForNextFrame(Minecraft.getInstance().font, lines, mouseX, mouseY);
        //?} else {
        /*graphics.renderComponentTooltip(Minecraft.getInstance().font, lines, mouseX, mouseY);
        *///?}
    }
}
