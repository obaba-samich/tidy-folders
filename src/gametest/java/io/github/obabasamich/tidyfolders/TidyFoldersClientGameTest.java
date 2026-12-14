package io.github.obabasamich.tidyfolders;

import io.github.obabasamich.tidyfolders.gui.WorldListWidgetAccessor;
import io.github.obabasamich.tidyfolders.gui.MultiplayerServerListWidgetAccessor;
import io.github.obabasamich.tidyfolders.gui.*;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotComparisonOptions;
import net.fabricmc.fabric.mixin.client.gametest.gui.ScreenAccessor;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.nbt.CompoundTag;
import io.github.obabasamich.tidyfolders.pack.PackFolderScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.joml.Vector2d;

import io.github.obabasamich.tidyfolders.gui.screen.PackFolderEditScreen;
import io.github.obabasamich.tidyfolders.pack.PackFolderMeta;
import io.github.obabasamich.tidyfolders.gui.FolderColor;
import io.github.obabasamich.tidyfolders.mixin.pack.PackSelectionScreenAccessor;
import io.github.obabasamich.tidyfolders.pack.PackFolderEntry;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.pack.PackFolders;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@SuppressWarnings("UnstableApiUsage")
public class TidyFoldersClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        // Singleplayer
        // Create a new world and navigate to the select world screen
        //noinspection EmptyTryBlock
        try (TestSingleplayerContext _ = context.worldBuilder().create()) {}
        context.waitForScreen(TitleScreen.class);
        context.clickScreenButton("menu.singleplayer");
        // Create a new folder and assert the select world screen root
        createNewFolder(context);
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-root").save());

        // Move the world into the folder
        clickListWidgetEntry(context, WorldSelectionList.WorldListEntry.class, 33);
        clickFolderMoveInto(context, SingleplayerFolderEntry.class);
        // Open the folder
        clickListWidgetEntry(context, SingleplayerFolderEntry.class, 24);
        // Create a new folder, section, and separator inside the folder and assert the select world screen folder
        createNewFolder(context);
        createNewEntry(context, "tidyfolders:entry.section");
        createNewEntry(context, "tidyfolders:entry.separator");
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-folder").save());

        // Move the section above the folder and assert the select world screen folder reordered
        clickListWidgetEntry(context, SingleplayerSectionEntry.class, 0);
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-folder-reordered").save());

        // Navigate back to the title screen and back to the folder. Meanwhile the world is "played without the mod":
        // its saved last played time no longer matches, and it must still be found by its folder name.
        context.clickScreenButton("gui.back");
        context.clickScreenButton("gui.cancel");
        context.runOnClient(client -> {
            try {
                Path gameDir = client.gameDirectory.toPath();
                CompoundTag root = FolderStore.read(gameDir, FolderStore.WORLDS);
                setLastPlayed(root, 1L);
                FolderStore.write(gameDir, FolderStore.WORLDS, root);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
        context.clickScreenButton("menu.singleplayer");
        context.waitTick();
        clickListWidgetEntry(context, SingleplayerFolderEntry.class, 33);
        context.clickScreenButton("tidyfolders:folder.openFolder");
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-folder-reopened").save());

        // Move entries out of the current folder and assert the select world screen root again
        clickListWidgetEntry(context, SingleplayerSectionEntry.class, 33);
        clickScreenButton(context, "←+");
        clickListWidgetEntry(context, SingleplayerFolderEntry.class, 33);
        clickScreenButton(context, "←+");
        clickListWidgetEntry(context, SingleplayerSeparatorEntry.class, 33);
        clickScreenButton(context, "←+");
        clickListWidgetEntry(context, WorldSelectionList.WorldListEntry.class, 33);
        clickScreenButton(context, "←+");
        context.clickScreenButton("gui.back");
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-root-move-entries-back").save());

        // Move entries back into the folder and assert the select world screen folder reopened again
        clickListWidgetEntry(context, SingleplayerSectionEntry.class, 33);
        clickFolderMoveInto(context, SingleplayerFolderEntry.class);
        clickListWidgetEntry(context, SingleplayerFolderEntry.class, 1, 33);
        clickFolderMoveInto(context, SingleplayerFolderEntry.class);
        clickListWidgetEntry(context, SingleplayerSeparatorEntry.class, 33);
        clickFolderMoveInto(context, SingleplayerFolderEntry.class);
        clickListWidgetEntry(context, WorldSelectionList.WorldListEntry.class, 33);
        clickFolderMoveInto(context, SingleplayerFolderEntry.class);
        clickListWidgetEntry(context, SingleplayerFolderEntry.class, 24);
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-folder-reopened").save());

        // Search finds worlds and folders in every folder; opening a found folder clears the search
        context.clickScreenButton("gui.back");
        setSearch(context, "world");
        context.runOnClient(client -> assertFound(getListWidget(client), WorldSelectionList.WorldListEntry.class, 1, SingleplayerFolderEntry.class, 0));
        setSearch(context, "folder");
        context.runOnClient(client -> assertFound(getListWidget(client), WorldSelectionList.WorldListEntry.class, 0, SingleplayerFolderEntry.class, 2));
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-search").save());
        context.runOnClient(client -> {
            WorldSelectionList list = (WorldSelectionList) getListWidget(client);
            SingleplayerFolderEntry inner = getListWidgetEntry(list, SingleplayerFolderEntry.class, 1);
            inner.entrySelectionConfirmed(list);
            if (!getSearchBox(client).getValue().isEmpty() || ((WorldListWidgetAccessor) list).tidyfolders_getCurrentFolder() != inner) {
                throw new AssertionError("Opening a found folder didn't open it");
            }
        });
        context.waitTick();
        context.clickScreenButton("gui.back");

        // Delete the folder and assert the select world screen root again
        context.clickScreenButton("gui.back");
        clickListWidgetEntry(context, SingleplayerFolderEntry.class, 33);
        context.clickScreenButton("selectWorld.delete");
        context.clickScreenButton("selectWorld.deleteButton");
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-root-delete-folder").save());

        testSingleplayerCustomIcon(context);

        // Navigate back to the title screen
        clickScreenButton(context, "←");
        context.waitForScreen(TitleScreen.class);

        // Multiplayer
        // Navigate to the multiplayer screen, skip the multiplayer warning screen, and add a new server
        context.clickScreenButton("menu.multiplayer");
        context.clickScreenButton("gui.proceed");
        context.clickScreenButton("selectServer.add");
        context.clickScreenButton("gui.done");
        // Create a new folder and assert the multiplayer screen root
        createNewFolder(context);
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-root").save());

        // Move the server into the folder
        clickListWidgetEntry(context, ServerSelectionList.OnlineServerEntry.class, 33);
        clickFolderMoveInto(context, MultiplayerFolderEntry.class);
        // Open the folder
        clickListWidgetEntry(context, MultiplayerFolderEntry.class, 24);
        // Create a new folder, section, and separator inside the folder and assert the multiplayer screen folder
        createNewFolder(context);
        createNewEntry(context, "tidyfolders:entry.section");
        createNewEntry(context, "tidyfolders:entry.separator");
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-folder").save());

        // Move the section above the folder and assert the multiplayer screen folder reordered
        clickListWidgetEntry(context, MultiplayerSectionEntry.class, 0);
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-folder-reordered").save());

        // Navigate back to the title screen and back to the folder
        context.clickScreenButton("gui.back");
        context.clickScreenButton("gui.cancel");
        context.clickScreenButton("menu.multiplayer");
        context.clickScreenButton("gui.proceed");
        context.waitTick();
        clickListWidgetEntry(context, MultiplayerFolderEntry.class, 33);
        context.clickScreenButton("tidyfolders:folder.openFolder");
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-folder-reopened").save());

        // Move entries out of the current folder and assert the multiplayer screen root again
        clickListWidgetEntry(context, ServerSelectionList.OnlineServerEntry.class, 33);
        clickScreenButton(context, "←+");
        clickListWidgetEntry(context, MultiplayerSectionEntry.class, 33);
        clickScreenButton(context, "←+");
        clickListWidgetEntry(context, MultiplayerFolderEntry.class, 33);
        clickScreenButton(context, "←+");
        clickListWidgetEntry(context, MultiplayerSeparatorEntry.class, 33);
        clickScreenButton(context, "←+");
        context.clickScreenButton("gui.back");
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-root-move-entries-back").save());

        // Move entries back into the folder and assert the multiplayer screen folder reopened again
        clickListWidgetEntry(context, ServerSelectionList.OnlineServerEntry.class, 33);
        clickFolderMoveInto(context, MultiplayerFolderEntry.class);
        clickListWidgetEntry(context, MultiplayerSectionEntry.class, 33);
        clickFolderMoveInto(context, MultiplayerFolderEntry.class);
        clickListWidgetEntry(context, MultiplayerFolderEntry.class, 1, 33);
        clickFolderMoveInto(context, MultiplayerFolderEntry.class);
        clickListWidgetEntry(context, MultiplayerSeparatorEntry.class, 33);
        clickFolderMoveInto(context, MultiplayerFolderEntry.class);
        clickListWidgetEntry(context, MultiplayerFolderEntry.class, 24);
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-folder-reopened").save());

        // Search finds servers by name or address and folders, in every folder, without the LAN list
        context.clickScreenButton("gui.back");
        setSearch(context, "minecraft serv");
        context.runOnClient(client -> assertFound(getListWidget(client), ServerSelectionList.OnlineServerEntry.class, 1, MultiplayerFolderEntry.class, 0));
        setSearch(context, "folder");
        context.runOnClient(client -> {
            assertFound(getListWidget(client), ServerSelectionList.OnlineServerEntry.class, 0, MultiplayerFolderEntry.class, 2);
            if (getListWidget(client).children().stream().anyMatch(ServerSelectionList.LANHeader.class::isInstance)) {
                throw new AssertionError("The LAN list shows while searching");
            }
        });
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-search").save());
        context.runOnClient(client -> {
            ServerSelectionList list = (ServerSelectionList) getListWidget(client);
            MultiplayerFolderEntry inner = getListWidgetEntry(list, MultiplayerFolderEntry.class, 1);
            ((MultiplayerServerListWidgetAccessor) list).tidyfolders_setCurrentFolder(inner);
            if (!getSearchBox(client).getValue().isEmpty() || ((MultiplayerServerListWidgetAccessor) list).tidyfolders_getCurrentFolder() != inner) {
                throw new AssertionError("Opening a found folder didn't open it");
            }
        });
        context.waitTick();
        context.clickScreenButton("gui.back");

        // Delete the folder and assert the multiplayer screen root again
        context.clickScreenButton("gui.back");
        clickListWidgetEntry(context, MultiplayerFolderEntry.class, 33);
        context.clickScreenButton("selectServer.delete");
        context.clickScreenButton("selectServer.deleteButton");
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-root-delete-folder").save());

        testMultiplayerCustomIcon(context);

        // Navigate back to the title screen
        clickScreenButton(context, "←");
        context.waitForScreen(TitleScreen.class);

        testResourcePacks(context);
    }

    /**
     * Resource pack folders are real folders: one folder with a pack, one pack in the root. Moves the root pack into the
     * folder with the folder's "+" button, back out with "←+", and makes a new folder with the toolbar's "+".
     */
    private void testResourcePacks(ClientGameTestContext context) {
        Path packDir = context.computeOnClient(Minecraft::getResourcePackDirectory);
        writePack(packDir.resolve("Faithful").resolve("inside"));
        writePack(packDir.resolve("outside"));
        context.clickScreenButton("menu.options");
        context.clickScreenButton("options.resourcepack");
        context.waitForScreen(PackSelectionScreen.class);
        context.waitTicks(2);
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("pack-screen-root").save());

        // Select the root pack by its name and move it into the folder
        clickPackEntry(context, "file/outside");
        context.runOnClient(client -> {
            PackFolderEntry folder = getPackFolder(client, "Faithful");
            Button moveInto = folder.getButtonMoveInto();
            moveInto.onClick(new MouseButtonEvent(moveInto.getX(), moveInto.getY(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
        });
        context.waitTicks(2);
        if (!Files.isDirectory(packDir.resolve("Faithful").resolve("outside")) || Files.exists(packDir.resolve("outside"))) {
            throw new AssertionError("The pack was not moved into the folder");
        }

        // Open the folder with the arrow on the right half of its icon
        context.runOnClient(client -> {
            PackFolderEntry folder = getPackFolder(client, "Faithful");
            getAvailableList(client).mouseClicked(new MouseButtonEvent(folder.getContentX() + 24, folder.getContentY() + 4, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
        });
        context.waitTicks(2);
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("pack-screen-folder").save());

        // Move it back out with the toolbar
        clickPackEntry(context, "file/Faithful/outside");
        clickScreenButton(context, "←+");
        context.waitTicks(2);
        if (!Files.isDirectory(packDir.resolve("outside"))) {
            throw new AssertionError("The pack was not moved back out of the folder");
        }

        // A move never replaces a file that is already there
        writePack(packDir.resolve("Faithful").resolve("inside2"));
        writePack(packDir.resolve("inside2"));
        if (PackFolders.move(packDir.resolve("inside2"), packDir.resolve("Faithful")) || !Files.isDirectory(packDir.resolve("inside2"))) {
            throw new AssertionError("A move replaced an existing pack");
        }

        // Back to the root
        clickScreenButton(context, "←");
        context.waitTicks(2);

        // Search finds packs in every folder and folders by name; opening a found folder clears the search
        setSearch(context, "faith");
        context.runOnClient(client -> getPackFolder(client, "Faithful"));
        context.runOnClient(client -> {
            PackFolders.open((PackSelectionScreen) client.gui.screen(), "Faithful");
            if (!getSearchBox(client).getValue().isEmpty() || !"Faithful".equals(((PackFolderScreen) client.gui.screen()).tidyfolders$getFolder())) {
                throw new AssertionError("Opening a found pack folder didn't open it");
            }
        });
        context.waitTicks(2);
        clickScreenButton(context, "←");
        context.waitTicks(2);

        // Folders nest: move a folder into another one with its "+" button, then back out with "←+"
        writePack(packDir.resolve("Inner").resolve("deep"));
        context.runOnClient(client -> ((PackSelectionScreenAccessor) client.gui.screen()).tidyfolders$reload());
        context.waitTicks(2);
        context.runOnClient(client -> {
            getAvailableList(client).setSelected(getPackFolder(client, "Inner"));
            Button moveInto = getPackFolder(client, "Faithful").getButtonMoveInto();
            moveInto.onClick(new MouseButtonEvent(moveInto.getX(), moveInto.getY(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
        });
        context.waitTicks(2);
        if (!Files.isDirectory(packDir.resolve("Faithful").resolve("Inner").resolve("deep"))) {
            throw new AssertionError("The folder was not moved into the other folder");
        }
        context.runOnClient(client -> PackFolders.open((PackSelectionScreen) client.gui.screen(), "Faithful"));
        context.waitTicks(2);
        context.runOnClient(client -> getAvailableList(client).setSelected(getPackFolder(client, "Inner")));
        clickScreenButton(context, "←+");
        context.waitTicks(2);
        if (!Files.isDirectory(packDir.resolve("Inner").resolve("deep"))) {
            throw new AssertionError("The folder was not moved back out");
        }
        clickScreenButton(context, "←");
        context.waitTicks(2);

        // Drag and drop: grab the root pack by its name, drop it on the folder, then drop it on the back button
        dragPack(context, "file/outside", client -> {
            PackFolderEntry folder = getPackFolder(client, "Faithful");
            return new Vector2d(folder.getContentX() + 60, folder.getContentY() + 10);
        });
        if (!Files.isDirectory(packDir.resolve("Faithful").resolve("outside")) || Files.exists(packDir.resolve("outside"))) {
            throw new AssertionError("Dragging the pack onto the folder did not move it");
        }
        context.runOnClient(client -> PackFolders.open((PackSelectionScreen) client.gui.screen(), "Faithful"));
        context.waitTicks(2);
        dragPack(context, "file/Faithful/outside", client -> {
            AbstractWidget back = findButton(client, "←");
            return new Vector2d(back.getX() + 5, back.getY() + 5);
        });
        if (!Files.isDirectory(packDir.resolve("outside"))) {
            throw new AssertionError("Dragging the pack onto the back button did not move it out");
        }
        clickScreenButton(context, "←");
        context.waitTicks(2);

        // Make a new folder
        clickScreenButton(context, "+");
        context.waitForScreen(PackFolderEditScreen.class);
        context.clickScreenButton("gui.done");
        context.waitForScreen(PackSelectionScreen.class);
        context.waitTicks(2);
        if (!Files.isDirectory(packDir.resolve(Component.translatable("tidyfolders:entry.new", Component.translatable("tidyfolders:folder.folder")).getString()))) {
            throw new AssertionError("The new folder was not created");
        }
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("pack-screen-new-folder").save());

        // Edit it with the toolbar's ✎: rename and give it a color, which goes into its folder.json
        String newFolderName = Component.translatable("tidyfolders:entry.new", Component.translatable("tidyfolders:folder.folder")).getString();
        context.runOnClient(client -> getAvailableList(client).setSelected(getPackFolder(client, newFolderName)));
        context.waitTick();
        clickScreenButton(context, "✎");
        context.waitForScreen(PackFolderEditScreen.class);
        context.runOnClient(client -> ((ScreenAccessor) client.gui.screen()).getRenderables().stream()
                .filter(net.minecraft.client.gui.components.EditBox.class::isInstance).map(net.minecraft.client.gui.components.EditBox.class::cast)
                .findFirst().orElseThrow().setValue("Colored"));
        context.runOnClient(client -> findButton(client, Component.translatable("tidyfolders:color", FolderColor.name(FolderColor.NONE)).getString()).onClick(new MouseButtonEvent(0, 0, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false));
        context.clickScreenButton("gui.done");
        context.waitForScreen(PackSelectionScreen.class);
        context.waitTicks(2);
        if (!Files.isDirectory(packDir.resolve("Colored")) || PackFolderMeta.color(packDir.resolve("Colored")) == FolderColor.NONE) {
            throw new AssertionError("The folder was not renamed or colored");
        }
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("pack-screen-colored-folder").save());

        // Delete it from the edit screen, after confirming
        context.runOnClient(client -> getAvailableList(client).setSelected(getPackFolder(client, "Colored")));
        context.waitTick();
        clickScreenButton(context, "✎");
        context.waitForScreen(PackFolderEditScreen.class);
        context.clickScreenButton("tidyfolders:pack.deleteFolder");
        context.waitForScreen(ConfirmScreen.class);
        context.clickScreenButton("selectWorld.deleteButton");
        context.waitForScreen(PackSelectionScreen.class);
        context.waitTicks(2);
        if (Files.exists(packDir.resolve("Colored"))) {
            throw new AssertionError("The folder was not deleted");
        }

        // The pack screen opens in the folder that was open last, unless that is turned off in the options
        context.runOnClient(client -> PackFolders.open((PackSelectionScreen) client.gui.screen(), "Faithful"));
        context.waitTicks(2);
        context.clickScreenButton("gui.done");
        context.clickScreenButton("options.resourcepack");
        context.waitForScreen(PackSelectionScreen.class);
        context.waitTicks(2);
        assertPackFolder(context, "Faithful");
        context.clickScreenButton("gui.done");
        context.runOnClient(unused -> TidyFolders.getInstance().options.rememberFolder.set(false));
        context.clickScreenButton("options.resourcepack");
        context.waitForScreen(PackSelectionScreen.class);
        context.waitTicks(2);
        assertPackFolder(context, "");
        context.runOnClient(unused -> TidyFolders.getInstance().options.rememberFolder.set(true));
        context.clickScreenButton("gui.done");
        context.clickScreenButton("gui.done");
        context.waitForScreen(TitleScreen.class);
    }

    private static void assertPackFolder(ClientGameTestContext context, String folder) {
        String open = context.computeOnClient(client -> ((PackFolderScreen) client.gui.screen()).tidyfolders$getFolder());
        if (!open.equals(folder)) {
            throw new AssertionError("The pack screen opened in '" + open + "', expected '" + folder + "'");
        }
    }

    /**
     * Presses on a pack's name, moves the mouse in steps and releases it over the target.
     */
    private void dragPack(ClientGameTestContext context, String id, java.util.function.Function<Minecraft, Vector2d> target) {
        context.runOnClient(client -> {
            TransferableSelectionList.Entry entry = getAvailableList(client).children().stream().filter(e -> e.getPackId().equals(id)).findFirst()
                    .orElseThrow(() -> new AssertionError("Could not find pack " + id));
            double x = entry.getContentX() + 60;
            double y = entry.getContentY() + 10;
            Vector2d to = target.apply(client);
            MouseButtonInfo left = new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0);
            client.gui.screen().mouseClicked(new MouseButtonEvent(x, y, left), false);
            for (int step = 1; step <= 4; step++) {
                double sx = x + (to.x - x) * step / 4;
                double sy = y + (to.y - y) * step / 4;
                client.gui.screen().mouseDragged(new MouseButtonEvent(sx, sy, left), (to.x - x) / 4, (to.y - y) / 4);
            }
            client.gui.screen().mouseReleased(new MouseButtonEvent(to.x, to.y, left));
        });
        context.waitTicks(2);
    }

    private static void setLastPlayed(CompoundTag folder, long lastPlayed) {
        for (net.minecraft.nbt.Tag tag : folder.getListOrEmpty("entries")) {
            if (tag instanceof CompoundTag entry) {
                if (entry.getStringOr("type", "").equals("minecraft:world")) {
                    entry.putLong("lastPlayed", lastPlayed);
                }
                setLastPlayed(entry, lastPlayed);
            }
        }
    }

    private static EditBox getSearchBox(Minecraft client) {
        return ((ScreenAccessor) client.gui.screen()).getRenderables().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast)
                .findFirst().orElseThrow(() -> new AssertionError("No search box"));
    }

    private static void setSearch(ClientGameTestContext context, String text) {
        context.runOnClient(client -> getSearchBox(client).setValue(text));
        context.waitTick();
    }

    private static void assertFound(ObjectSelectionList<?> list, Class<?> itemClass, int items, Class<?> folderClass, int folders) {
        long foundItems = list.children().stream().filter(itemClass::isInstance).count();
        long foundFolders = list.children().stream().filter(folderClass::isInstance).count();
        if (foundItems != items || foundFolders != folders) {
            throw new AssertionError("Search found " + foundItems + " items and " + foundFolders + " folders, expected " + items + " and " + folders);
        }
    }

    private static AbstractWidget findButton(Minecraft client, String text) {
        return ((ScreenAccessor) client.gui.screen()).getRenderables().stream()
                .filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(widget -> text.equals(widget.getMessage().getString()))
                .findAny().orElseThrow(() -> new AssertionError("Could not find button " + text));
    }

    private static void writePack(Path dir) {
        try {
            Files.createDirectories(dir);
            Files.writeString(dir.resolve("pack.mcmeta"), "{\"pack\":{\"description\":\"Test pack\",\"min_format\":[90,0],\"max_format\":[200,0]}}");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private TransferableSelectionList getAvailableList(Minecraft client) {
        return ((PackSelectionScreenAccessor) client.gui.screen()).tidyfolders$getAvailablePackList();
    }

    private PackFolderEntry getPackFolder(Minecraft client, String name) {
        return getAvailableList(client).children().stream()
                .filter(PackFolderEntry.class::isInstance).map(PackFolderEntry.class::cast)
                .filter(entry -> entry.getNarration().getString().contains(name))
                .findFirst().orElseThrow(() -> new AssertionError("Could not find pack folder " + name));
    }

    private void clickPackEntry(ClientGameTestContext context, String id) {
        context.runOnClient(client -> {
            TransferableSelectionList list = getAvailableList(client);
            TransferableSelectionList.Entry entry = list.children().stream().filter(e -> e.getPackId().equals(id)).findFirst()
                    .orElseThrow(() -> new AssertionError("Could not find pack " + id + " in " + list.children()));
            list.setSelected(entry);
        });
        context.waitTick();
    }

    private void testSingleplayerCustomIcon(ClientGameTestContext context) {
        // Add a green custom icon
        context.runOnClient(client -> {
            ObjectSelectionList<?> listWidget = getListWidget(client);
            SingleplayerFolderEntry entry = getListWidgetEntry(listWidget, SingleplayerFolderEntry.class, 0);
            NativeImage image = new NativeImage(64, 64, true);
            image.fillRect(0, 0, 64, 64, 0xFF00FF00);
            entry.getCustomIconTexture().upload(image);
        });
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-root-custom-icon").save());
        // Test serialization
        context.clickScreenButton("gui.cancel");
        context.clickScreenButton("menu.singleplayer");
        context.waitTick();
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-root-custom-icon").save());
        // A folder color is saved in organizable_worlds.dat and read back
        context.runOnClient(client -> getListWidgetEntry(getListWidget(client), SingleplayerFolderEntry.class, 0).setColor(0x4878E8));
        context.clickScreenButton("gui.cancel");
        context.clickScreenButton("menu.singleplayer");
        context.waitTick();
        context.runOnClient(client -> {
            SingleplayerFolderEntry folder = getListWidgetEntry(getListWidget(client), SingleplayerFolderEntry.class, 0);
            if (folder.getColor() != 0x4878E8) {
                throw new AssertionError("The folder color was not saved");
            }
            folder.setColor(FolderColor.NONE);
        });
        // Delete the custom icon
        clickListWidgetEntry(context, SingleplayerFolderEntry.class, 33);
        context.clickScreenButton("selectWorld.edit");
        context.clickScreenButton("tidyfolders:entry.icon.delete");
        context.waitForScreen(ConfirmScreen.class);
        context.clickScreenButton("tidyfolders:entry.icon.delete");
        context.clickScreenButton("gui.done");
        context.clickScreenButton("gui.cancel");
        context.clickScreenButton("menu.singleplayer");
        context.waitTick();
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("select-world-screen-root-delete-folder").save());
    }

    private void testMultiplayerCustomIcon(ClientGameTestContext context) {
        // Add a green custom icon
        context.runOnClient(client -> {
            ObjectSelectionList<?> listWidget = getListWidget(client);
            MultiplayerFolderEntry entry = getListWidgetEntry(listWidget, MultiplayerFolderEntry.class, 0);
            NativeImage image = new NativeImage(64, 64, true);
            image.fillRect(0, 0, 64, 64, 0xFF00FF00);
            entry.getCustomIconTexture().upload(image);
        });
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-root-custom-icon").save());
        // Test serialization
        context.clickScreenButton("gui.cancel");
        context.clickScreenButton("menu.multiplayer");
        context.clickScreenButton("gui.proceed");
        context.waitTick();
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-root-custom-icon").save());
        // Delete the custom icon
        clickListWidgetEntry(context, MultiplayerFolderEntry.class, 33);
        context.clickScreenButton("selectServer.edit");
        context.clickScreenButton("tidyfolders:entry.icon.delete");
        context.waitForScreen(ConfirmScreen.class);
        context.clickScreenButton("tidyfolders:entry.icon.delete");
        context.clickScreenButton("gui.done");
        context.clickScreenButton("gui.cancel");
        context.clickScreenButton("menu.multiplayer");
        context.clickScreenButton("gui.proceed");
        context.waitTick();
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("multiplayer-screen-root-delete-folder").save());
    }

    private void createNewFolder(ClientGameTestContext context) {
        createNewEntry(context, "tidyfolders:folder.folder");
    }

    private void createNewEntry(ClientGameTestContext context, String translationKey) {
        // Click the add entry button
        clickScreenButton(context, "+");
        // Assert the new entry screen
        context.assertScreenshotEquals(TestScreenshotComparisonOptions.of("new-folder-screen").save());
        // Click the entry type button
        context.clickScreenButton(translationKey);
        // Finish creating the new entry
        context.clickScreenButton("gui.done");
    }

    private void clickScreenButton(ClientGameTestContext context, String text) {
        AbstractWidget widget = context.computeOnClient(client -> Optional.ofNullable(client.gui.screen())
                .map(ScreenAccessor.class::cast)
                .map(ScreenAccessor::getRenderables)
                .orElse(List.of())
                .stream()
                .filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast)
                .filter(clickableWidget -> text.equals(clickableWidget.getMessage().getString()))
                .findAny()
                .orElseThrow(() -> new AssertionError("Could not find button '%s' in screen '%s'".formatted(text, Optionull.map(client.gui.screen(), screen -> screen.getClass().getName()))))
        );
        // Move mouse
        setCursorPos(context, widget.getX(), widget.getY());
        // Click
        context.runOnClient(unused -> widget.onClick(new MouseButtonEvent(widget.getX(), widget.getY(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false));
    }

    private <T extends ObjectSelectionList.Entry<? super T>> void clickListWidgetEntry(ClientGameTestContext context, Class<T> entryClass, int xOffset) {
        clickListWidgetEntry(context, entryClass, 0, xOffset);
    }

    private <T extends ObjectSelectionList.Entry<? super T>> void clickListWidgetEntry(ClientGameTestContext context, Class<T> entryClass, int ordinal, int xOffset) {
        T entry = context.computeOnClient(client -> {
            ObjectSelectionList<?> listWidget = getListWidget(client);
            return getListWidgetEntry(listWidget, entryClass, ordinal);
        });
        int x = entry.getContentX() + xOffset;
        int y = entry.getContentY();
        // Move mouse
        setCursorPos(context, x, y);
        // Click
        context.runOnClient(client -> {
            ObjectSelectionList<?> listWidget = getListWidget(client);
            listWidget.mouseClicked(new MouseButtonEvent(x, y, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
        });
    }

    private <T extends ObjectSelectionList.Entry<? super T> & AbstractFolderEntry<?, ? super T>> void clickFolderMoveInto(ClientGameTestContext context, Class<T> folderClass) {
        T folderEntry = context.computeOnClient(client -> {
            ObjectSelectionList<?> listWidget = getListWidget(client);
            return getListWidgetEntry(listWidget, folderClass, 0);
        });

        // Move mouse
        setCursorPos(context, folderEntry.getButtonMoveInto().getX(), folderEntry.getButtonMoveInto().getY());
        // Click
        context.runOnClient(unused -> folderEntry.getButtonMoveInto().onClick(new MouseButtonEvent(folderEntry.getButtonMoveInto().getX(), folderEntry.getButtonMoveInto().getY(), new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false));
    }

    private ObjectSelectionList<?> getListWidget(Minecraft client) {
        return Optional.ofNullable(client.gui.screen())
                .map(ScreenAccessor.class::cast)
                .map(ScreenAccessor::getRenderables)
                .orElse(List.of())
                .stream()
                .filter(ObjectSelectionList.class::isInstance)
                .map(ObjectSelectionList.class::cast)
                .findAny()
                .orElseThrow(() -> new AssertionError("Could not find list widget in screen '%s'".formatted((Object) Optionull.map(client.gui.screen(), screen -> screen.getClass().getName()))));
    }

    @SuppressWarnings("unchecked")
    private <T extends ObjectSelectionList.Entry<? super T>> T getListWidgetEntry(ObjectSelectionList<?> listWidget, Class<T> entryClass, int ordinal) {
        return (T) listWidget.children().stream()
                .filter(entryClass::isInstance)
                .skip(ordinal)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Could not find entry of type '%s' with ordinal '%s' in list widget '%s' with entries '%s'".formatted(entryClass.getName(), ordinal, listWidget.getClass().getName(), listWidget.children())));
    }

    private void setCursorPos(ClientGameTestContext context, int x, int y) {
        var screenPos = getScreenPos(context, x, y);
        context.getInput().setCursorPos(screenPos.x, screenPos.y);
    }

    private Vector2d getScreenPos(ClientGameTestContext context, int x, int y) {
        return context.computeOnClient(client -> {
            Window window = client.getWindow();
            return new Vector2d(
                    (double) x * window.getScreenWidth() / window.getGuiScaledWidth(),
                    (double) y * window.getScreenHeight() / window.getGuiScaledHeight()
            );
        });
    }
}
