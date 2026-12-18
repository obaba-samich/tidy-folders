package io.github.obabasamich.tidyfolders.selftest;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.obabasamich.tidyfolders.FolderStore;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.gui.MultiplayerFolderEntry;
import io.github.obabasamich.tidyfolders.gui.MultiplayerServerListWidgetAccessor;
import io.github.obabasamich.tidyfolders.gui.SingleplayerFolderEntry;
import io.github.obabasamich.tidyfolders.gui.WorldListWidgetAccessor;
import io.github.obabasamich.tidyfolders.mixin.accessor.ScreenRenderablesAccessor;
import io.github.obabasamich.tidyfolders.mixin.pack.PackSelectionScreenAccessor;
import io.github.obabasamich.tidyfolders.pack.PackFolderEntry;
import io.github.obabasamich.tidyfolders.pack.PackFolderScreen;
import io.github.obabasamich.tidyfolders.pack.PackFolders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
//?}
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

/**
 * A self-test that works the same on every Minecraft version and mod loader, unlike Fabric's client game tests.
 * Started with {@code -Dtidyfolders.selftest=true}: from the title screen it makes a folder on the world, server and
 * resource pack screens with the real buttons, moves an entry in and out, checks the files on disk, writes
 * {@code tidyfolders-selftest.txt} (PASS or FAIL and why) to the game folder and quits.
 * <p>
 * The test instance needs one world in {@code saves/}; the packs and the server are made here. Never run it on a real
 * game folder: it changes the folder files.
 */
public final class SelfTest {
    public static final boolean ENABLED = Boolean.getBoolean("tidyfolders.selftest");
    private static final String SERVER = "Self Test Server";
    private static final String PACK_FOLDER = "Self Test Folder";
    private static final String PACK = "self test pack";
    private static final int TIMEOUT_TICKS = 600;
    private static final List<Step> STEPS = new ArrayList<>();
    private static int index;
    private static int waited;
    private static boolean done;
    private static Minecraft minecraft;
    private static SingleplayerFolderEntry worldFolder;
    private static MultiplayerFolderEntry serverFolder;

    private SelfTest() {
    }

    private record Step(String name, BooleanSupplier run) {
    }

    // Each step runs every tick until it returns true, or fails after the timeout
    private static void step(String name, BooleanSupplier run) {
        STEPS.add(new Step(name, run));
    }

    private static void action(String name, Runnable run) {
        step(name, () -> {
            run.run();
            return true;
        });
    }

    public static void tick(Minecraft client) {
        if (done) {
            return;
        }
        if (STEPS.isEmpty()) {
            minecraft = client;
            buildSteps();
        }
        Step current = STEPS.get(index);
        try {
            if (current.run().getAsBoolean()) {
                TidyFolders.LOGGER.info("[selftest] {}: ok", current.name());
                index++;
                waited = 0;
                if (index == STEPS.size()) {
                    finish("PASS");
                }
            } else if (++waited > TIMEOUT_TICKS) {
                finish("FAIL: timed out at '" + current.name() + "' on " + describe(screen()));
            }
        } catch (Throwable t) {
            TidyFolders.LOGGER.error("[selftest] {} failed", current.name(), t);
            finish("FAIL: '" + current.name() + "': " + t);
        }
    }

    private static void finish(String result) {
        done = true;
        TidyFolders.LOGGER.info("[selftest] {}", result);
        try {
            Files.writeString(minecraft.gameDirectory.toPath().resolve("tidyfolders-selftest.txt"), result + System.lineSeparator());
        } catch (IOException e) {
            TidyFolders.LOGGER.error("[selftest] Couldn't write the result", e);
        }
        minecraft.stop();
    }

    private static void buildSteps() {
        Path gameDir = minecraft.gameDirectory.toPath();
        step("title screen", () -> screen() instanceof TitleScreen);
        action("make packs", () -> {
            try {
                writePack(gameDir.resolve("resourcepacks").resolve(PACK_FOLDER).resolve("inside pack"));
                writePack(gameDir.resolve("resourcepacks").resolve(PACK));
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        });
        action("add server", () -> {
            ServerList servers = new ServerList(minecraft);
            servers.load();
            servers.add(new ServerData(SERVER, "127.0.0.1", ServerData.Type.OTHER), false);
            servers.save();
        });

        // Worlds: new folder, move the world in, open it, and it is still there after reopening
        action("open worlds", () -> setScreen(new SelectWorldScreen(new TitleScreen())));
        step("world listed", () -> screen() instanceof SelectWorldScreen && first(list(), WorldSelectionList.WorldListEntry.class) != null);
        action("folder buttons apart", SelfTest::checkToolbar);
        action("new world folder", () -> press(button("+")));
        step("world folder screen", () -> screen() != null && !(screen() instanceof SelectWorldScreen));
        action("world folder done", () -> press(button(CommonComponents.GUI_DONE.getString())));
        step("world folder made", () -> screen() instanceof SelectWorldScreen && (worldFolder = first(list(), SingleplayerFolderEntry.class)) != null);
        action("move world in", () -> {
            WorldSelectionList list = (WorldSelectionList) list();
            list.setSelected(first(list, WorldSelectionList.WorldListEntry.class));
            ((SelectWorldScreen) screen()).updateButtonStatus(null);
            press(worldFolder.getButtonMoveInto());
            check(first(list, WorldSelectionList.WorldListEntry.class) == null, "the world is still in the open folder");
            check(worldFolder.getWorldEntries().size() == 1, "the folder doesn't hold the world");
        });
        action("open world folder", () -> {
            worldFolder.entrySelectionConfirmed((WorldSelectionList) list());
            check(((WorldListWidgetAccessor) list()).tidyfolders_getCurrentFolder() == worldFolder, "the folder didn't open");
            check(first(list(), WorldSelectionList.WorldListEntry.class) != null, "the world isn't in the opened folder");
        });
        action("leave worlds", () -> setScreen(new TitleScreen()));
        action("worlds saved", () -> check(hasFolder(gameDir, FolderStore.WORLDS), "organizable_worlds.dat has no folder"));
        action("reopen worlds", () -> setScreen(new SelectWorldScreen(new TitleScreen())));
        step("world folder remembered", () -> screen() instanceof SelectWorldScreen
                && !((WorldListWidgetAccessor) list()).tidyfolders_isRootFolder()
                && first(list(), WorldSelectionList.WorldListEntry.class) != null);
        action("leave worlds again", () -> setScreen(new TitleScreen()));

        // Servers: the same, plus the search box finding the server inside the folder
        action("open servers", () -> setScreen(new JoinMultiplayerScreen(new TitleScreen())));
        step("server listed", () -> screen() instanceof JoinMultiplayerScreen && first(list(), ServerSelectionList.OnlineServerEntry.class) != null);
        action("new server folder", () -> press(button("+")));
        step("server folder screen", () -> screen() != null && !(screen() instanceof JoinMultiplayerScreen));
        action("server folder done", () -> press(button(CommonComponents.GUI_DONE.getString())));
        step("server folder made", () -> screen() instanceof JoinMultiplayerScreen && (serverFolder = first(list(), MultiplayerFolderEntry.class)) != null);
        action("move server in", () -> {
            ServerSelectionList list = (ServerSelectionList) list();
            list.setSelected(first(list, ServerSelectionList.OnlineServerEntry.class));
            press(serverFolder.getButtonMoveInto());
            check(first(list, ServerSelectionList.OnlineServerEntry.class) == null, "the server is still in the open folder");
        });
        action("search servers", () -> {
            searchBox().setValue("self test");
            check(first(list(), ServerSelectionList.OnlineServerEntry.class) != null, "search didn't find the server in the folder");
            searchBox().setValue("");
        });
        action("open server folder", () -> {
            ((MultiplayerServerListWidgetAccessor) list()).tidyfolders_setCurrentFolder(serverFolder);
            check(first(list(), ServerSelectionList.OnlineServerEntry.class) != null, "the server isn't in the opened folder");
        });
        action("leave servers", () -> setScreen(new TitleScreen()));
        action("servers saved", () -> check(hasFolder(gameDir, FolderStore.SERVERS), "organizable_servers.dat has no folder"));

        // Resource packs: real folders, the pack file moves in and back out
        // 26.1 and 26.2 take an extra "in world" flag
        //? if >=26.3 || <26.1 {
        action("open options", () -> setScreen(new OptionsScreen(new TitleScreen(), minecraft.options)));
        //?} else {
        /*action("open options", () -> setScreen(new OptionsScreen(new TitleScreen(), minecraft.options, false)));
        *///?}
        action("open packs", () -> press(button(Component.translatable("options.resourcepack").getString() + "...", Component.translatable("options.resourcepack").getString())));
        step("pack folder listed", () -> screen() instanceof PackSelectionScreen && packFolder() != null);
        action("select pack", () -> {
            TransferableSelectionList available = available();
            available.setSelected(available.children().stream().filter(entry -> entry.getPackId().equals("file/" + PACK)).findFirst()
                    .orElseThrow(() -> new AssertionError("the pack isn't listed")));
        });
        // The folder's + button follows the selection when the list is drawn
        step("move pack in", () -> {
            if (!packFolder().getButtonMoveInto().active) {
                return false;
            }
            press(packFolder().getButtonMoveInto());
            return true;
        });
        step("pack moved in", () -> Files.isDirectory(gameDir.resolve("resourcepacks").resolve(PACK_FOLDER).resolve(PACK)));
        action("open pack folder", () -> {
            PackFolders.open((PackSelectionScreen) screen(), PACK_FOLDER);
            check(PACK_FOLDER.equals(((PackFolderScreen) screen()).tidyfolders$getFolder()), "the pack folder didn't open");
        });
        step("pack shown in folder", () -> available().children().stream().anyMatch(entry -> entry.getPackId().equals("file/" + PACK_FOLDER + "/" + PACK)));
        action("select pack in folder", () -> {
            TransferableSelectionList available = available();
            available.setSelected(available.children().stream().filter(entry -> entry.getPackId().equals("file/" + PACK_FOLDER + "/" + PACK)).findFirst().orElseThrow());
        });
        // The toolbar follows the selection on the next tick
        step("move pack out", () -> {
            AbstractWidget moveBack = button("←+");
            if (!moveBack.active) {
                return false;
            }
            press(moveBack);
            return true;
        });
        step("pack moved out", () -> Files.isDirectory(gameDir.resolve("resourcepacks").resolve(PACK)));
        action("leave packs", () -> setScreen(new TitleScreen()));
    }

    private static Screen screen() {
        return minecraft.gui.screen();
    }

    // The five folder buttons must not cover each other, and with FancyMenu installed each needs its own id so its
    // layout editor can move them one by one
    private static void checkToolbar() {
        List<AbstractWidget> buttons = new ArrayList<>();
        for (String id : new String[]{"tidyfolders_back", "tidyfolders_move_back", "tidyfolders_new_folder", "tidyfolders_edit", "tidyfolders_options"}) {
            AbstractWidget found = null;
            for (Object child : screen().children()) {
                if (child instanceof AbstractWidget widget && id.equals(fancyMenuId(widget))) {
                    found = widget;
                }
            }
            check(found != null || !io.github.obabasamich.tidyfolders.Platform.isModLoaded("fancymenu"), "FancyMenu can't find " + id);
            if (found != null) {
                buttons.add(found);
            }
        }
        for (int i = 0; i < buttons.size(); i++) {
            for (int j = i + 1; j < buttons.size(); j++) {
                check(!overlap(buttons.get(i), buttons.get(j)), fancyMenuId(buttons.get(i)) + " covers " + fancyMenuId(buttons.get(j)));
            }
        }
    }

    // Whether two widgets share any pixel (ScreenRectangle.intersects is newer than 1.21.6)
    private static boolean overlap(net.minecraft.client.gui.components.AbstractWidget a, net.minecraft.client.gui.components.AbstractWidget b) {
        return a.getX() < b.getX() + b.getWidth() && b.getX() < a.getX() + a.getWidth()
                && a.getY() < b.getY() + b.getHeight() && b.getY() < a.getY() + a.getHeight();
    }

    private static String fancyMenuId(AbstractWidget widget) {
        try {
            return (String) widget.getClass().getMethod("getWidgetIdentifierFancyMenu").invoke(widget);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static void setScreen(Screen screen) {
        minecraft.gui.setScreen(screen);
    }

    private static void check(boolean ok, String failure) {
        if (!ok) {
            throw new AssertionError(failure);
        }
    }

    private static String describe(Screen screen) {
        return screen == null ? "no screen" : screen.getClass().getName();
    }

    private static List<AbstractWidget> widgets() {
        List<AbstractWidget> widgets = new ArrayList<>();
        for (Object renderable : ((ScreenRenderablesAccessor) screen()).tidyfolders$getRenderables()) {
            if (renderable instanceof AbstractWidget widget) {
                widgets.add(widget);
            }
        }
        return widgets;
    }

    private static AbstractWidget button(String... texts) {
        for (AbstractWidget widget : widgets()) {
            for (String text : texts) {
                if (text.equals(widget.getMessage().getString())) {
                    return widget;
                }
            }
        }
        throw new AssertionError("no button " + String.join(" / ", texts) + " on " + describe(screen()));
    }

    private static EditBox searchBox() {
        return widgets().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).findFirst()
                .orElseThrow(() -> new AssertionError("no search box"));
    }

    private static void press(AbstractWidget widget) {
        check(widget.active, "the button " + widget.getMessage().getString() + " is disabled");
        //? if >=1.21.9 {
        widget.onClick(new MouseButtonEvent(widget.getX() + 1, widget.getY() + 1, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
        //?} else {
        /*widget.onClick(widget.getX() + 1, widget.getY() + 1);
        *///?}
    }

    private static ObjectSelectionList<?> list() {
        return widgets().stream().filter(ObjectSelectionList.class::isInstance).map(widget -> (ObjectSelectionList<?>) widget).findFirst()
                .orElseThrow(() -> new AssertionError("no list on " + describe(screen())));
    }

    private static <T> T first(ObjectSelectionList<?> list, Class<T> type) {
        for (Object entry : list.children()) {
            if (type.isInstance(entry)) {
                return type.cast(entry);
            }
        }
        return null;
    }

    private static TransferableSelectionList available() {
        return ((PackSelectionScreenAccessor) screen()).tidyfolders$getAvailablePackList();
    }

    private static PackFolderEntry packFolder() {
        return available().children().stream().filter(PackFolderEntry.class::isInstance).map(PackFolderEntry.class::cast)
                .filter(folder -> folder.getFolder().equals(PACK_FOLDER)).findFirst().orElse(null);
    }

    private static boolean hasFolder(Path gameDir, String file) {
        try {
            CompoundTag root = FolderStore.read(gameDir, file);
            return root != null && root.toString().contains(TidyFolders.LEGACY_NAMESPACE + ":folder");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    // A pack every version lists, even if it calls it incompatible
    private static void writePack(Path dir) throws IOException {
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("pack.mcmeta"), "{\"pack\":{\"pack_format\":34,\"supported_formats\":[1,200],\"min_format\":1,\"max_format\":200,\"description\":\"Tidy Folders self-test\"}}");
    }
}
