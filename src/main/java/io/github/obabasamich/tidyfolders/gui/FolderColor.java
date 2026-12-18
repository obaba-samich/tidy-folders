package io.github.obabasamich.tidyfolders.gui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * The folder colors, the same list on every screen. A color is stored as 0xRRGGBB, {@link #NONE} keeps the plain
 * folder icon.
 */
public final class FolderColor {
    public static final int NONE = -1;

    /**
     * The color saved in an entry, or {@link #NONE}.
     */
    public static int read(net.minecraft.nbt.CompoundTag tag) {
        //? if >=1.21.5 {
        return tag.getIntOr("color", NONE);
        //?} else {
        /*return tag.contains("color") ? tag.getInt("color") : NONE;
        *///?}
    }
    private static final String[] NAMES = {"none", "red", "orange", "yellow", "lime", "green", "cyan", "blue", "purple", "pink", "gray"};
    private static final int[] COLORS = {NONE, 0xE04848, 0xF08A30, 0xF2D640, 0x8CE040, 0x3CA850, 0x40C8D8, 0x4878E8, 0x9858D8, 0xF078B8, 0x9A9A9A};

    private FolderColor() {
    }

    public static Component name(int color) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == color) {
                return Component.translatable("tidyfolders:color." + NAMES[i]);
            }
        }
        return Component.literal(toHex(color));
    }

    /**
     * The next color in the list, back to none after the last one.
     */
    public static int next(int color) {
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == color) {
                return COLORS[(i + 1) % COLORS.length];
            }
        }
        return NONE;
    }

    /**
     * A button that steps through the colors, like the other option buttons.
     */
    public static Button button(IntSupplier get, IntConsumer set, int width) {
        return Button.builder(label(get.getAsInt()), button -> {
            set.accept(next(get.getAsInt()));
            button.setMessage(label(get.getAsInt()));
        }).width(width).build();
    }

    private static Component label(int color) {
        Component name = name(color);
        return Component.translatable("tidyfolders:color", color == NONE ? name : name.copy().withColor(0xFF000000 | color));
    }

    public static String toHex(int color) {
        return String.format(Locale.ROOT, "#%06X", color & 0xFFFFFF);
    }

    /**
     * Parses "#RRGGBB", or returns {@link #NONE}.
     */
    public static int parse(String text) {
        if (text != null && text.length() == 7 && text.charAt(0) == '#') {
            try {
                return Integer.parseInt(text.substring(1), 16);
            } catch (NumberFormatException ignored) {
            }
        }
        return NONE;
    }
}
