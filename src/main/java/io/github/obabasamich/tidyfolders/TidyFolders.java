package io.github.obabasamich.tidyfolders;

import io.github.obabasamich.tidyfolders.api.EntryType;
import io.github.obabasamich.tidyfolders.mixin.WorldSelectionListMixin;
import io.github.obabasamich.tidyfolders.gui.IconPixels;
import io.github.obabasamich.tidyfolders.mixin.accessor.FaviconTextureAccessor;
import io.github.obabasamich.tidyfolders.mixin.accessor.NativeImageInvoker;
import io.github.obabasamich.tidyfolders.option.TidyFoldersOptions;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.util.Comparator;
import java.util.List;

public class TidyFolders {
    public static final String MOD_ID = "tidyfolders";
    /** Namespace of the entry types stored in organizable_worlds.dat and organizable_servers.dat by Folders!, kept so old data still loads. */
    public static final String LEGACY_NAMESPACE = "organizableplayscreens";
    public static final String MOD_NAME = "Tidy Folders";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    /** The screen that replaces the one being removed, while its {@code removed()} runs. */
    public static final ThreadLocal<Screen> REMOVED_NEW_SCREEN = new ThreadLocal<>();
    public static final Identifier OPTIONS_BUTTON_ENABLED = Identifier.fromNamespaceAndPath(MOD_ID, "options/enabled");
    public static final Identifier OPTIONS_BUTTON_DISABLED = Identifier.fromNamespaceAndPath(MOD_ID, "options/disabled");
    public static final Identifier OPTIONS_BUTTON_FOCUSED = Identifier.fromNamespaceAndPath(MOD_ID, "options/focused");
    // Screen's own constants are private since 26.4
    public static final Identifier INWORLD_HEADER_SEPARATOR = Identifier.withDefaultNamespace("textures/gui/inworld_header_separator.png");
    public static final Identifier INWORLD_FOOTER_SEPARATOR = Identifier.withDefaultNamespace("textures/gui/inworld_footer_separator.png");
    public static final Tooltip MOVE_ENTRY_INTO_TOOLTIP = Tooltip.create(Component.translatable(MOD_ID + ":folder.moveInto"));
    public static final Tooltip MOVE_ENTRY_BACK_TOOLTIP = Tooltip.create(Component.translatable(MOD_ID + ":folder.moveBack"));
    private static TidyFolders instance;
    public final TidyFoldersOptions options;

    private TidyFolders() {
        options = new TidyFoldersOptions();
    }

    /**
     * Made on first use, so no loader has to start the mod: everything it does starts from a vanilla screen.
     */
    public static synchronized TidyFolders getInstance() {
        if (instance == null) {
            instance = new TidyFolders();
            LOGGER.info(MOD_NAME + " initialized.");
        }
        return instance;
    }

    /**
     * Sorts a list of {@link WorldSelectionList.WorldListEntry} with {@link net.minecraft.world.level.storage.LevelSummary#compareTo(net.minecraft.world.level.storage.LevelSummary)}.
     *
     * @param worldEntries The list of {@link WorldSelectionList.WorldListEntry} to sort.
     */
    public static void sortWorldEntries(List<WorldSelectionList.WorldListEntry> worldEntries) {
        worldEntries.sort(Comparator.comparing(worldEntry -> ((WorldSelectionListMixin.WorldEntryAccessor) worldEntry).getSummary()));
    }

    public static void updateEntryNbt(CompoundTag nbtEntry, boolean multiplayer) {
        if (nbtEntry.getString("type").isEmpty()) {
            nbtEntry.putString("type", nbtEntry.getBooleanOr("type", false) ? EntryType.FOLDER.id().toString() : multiplayer ? "minecraft:server" : "minecraft:world");
        }
    }

    // Toasts moved: getToasts() before 1.21.2, getToastManager() until 26.2, the gui after that
    public static void toast(net.minecraft.client.gui.components.toasts.Toast toast) {
        //? if >=1.21.2 {
        Minecraft.getInstance().gui.toastManager().addToast(toast);
        //?} else {
        /*Minecraft.getInstance().getToasts().addToast(toast);
        *///?}
    }

    public static NativeImage readCustomIcon(CompoundTag nbtEntry) {
        // getByteArray returns an Optional from 1.21.5, an empty array for a missing key before that
        //? if >=1.21.5 {
        return nbtEntry.getByteArray("customIcon").map(customIconBytes -> {
        //?} else {
        /*return java.util.Optional.of(nbtEntry.getByteArray("customIcon")).filter(bytes -> bytes.length > 0).map(customIconBytes -> {
        *///?}
            try {
                return NativeImage.read(customIconBytes);
            } catch (IOException e) {
                LOGGER.error("Failed to read custom icon for entry {}", nbtEntry, e);
            }
            return null;
        }).orElse(null);
    }

    public static <E extends ObjectSelectionList.Entry<E>> @NotNull FaviconTexture uploadCustomIcon(@NotNull E entry, @Nullable NativeImage customIconImage) {
        FaviconTexture texture = FaviconTextureAccessor.create(Minecraft.getInstance().getTextureManager(), Identifier.fromNamespaceAndPath(MOD_ID, "custom_icon/" + System.identityHashCode(entry)));
        if (customIconImage == null) return texture;

        try {
            texture.upload(customIconImage);
        } catch (Exception e) {
            LOGGER.error("Invalid icon for entry {}", entry, e);
        }
        return texture;
    }

    public static @Nullable NativeImage copyCustomIcon(@NotNull FaviconTexture oldCustomIconTexture) {
        NativeImage oldImage = ((IconPixels) oldCustomIconTexture).tidyfolders$pixels();
        if (oldImage == null) return null;

        NativeImage newImage = new NativeImage(oldImage.format(), oldImage.getWidth(), oldImage.getHeight(), false);
        newImage.copyFrom(oldImage);
        return newImage;
    }

    public static void writeCustomIcon(CompoundTag nbtEntry, @NotNull FaviconTexture customIconTexture) {
        NativeImage pixels = ((IconPixels) customIconTexture).tidyfolders$pixels();
        if (pixels == null) return;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        WritableByteChannel channel = Channels.newChannel(out);
        ((NativeImageInvoker) (Object) pixels).invokeWriteToChannel(channel);
        nbtEntry.putByteArray("customIcon", out.toByteArray());
    }
}
