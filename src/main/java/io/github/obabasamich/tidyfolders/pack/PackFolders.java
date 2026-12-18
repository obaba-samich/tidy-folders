package io.github.obabasamich.tidyfolders.pack;

import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.mixin.accessor.AbstractSelectionListAccessor;
import io.github.obabasamich.tidyfolders.mixin.pack.PackSelectionScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackLocationInfo;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.Locale;
import java.nio.file.DirectoryStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Resource pack folders are real folders inside resourcepacks/. Packs in them get the folder path in their id,
 * like file/Faithful/x.zip. Based on Organize by Creeperkatze (LGPL-3.0, relicensed here under GPL-3.0).
 */
public final class PackFolders {
    //? if >=1.21.9 {
    private static final int TF_FIRST_ROW = 1;
    //?} else {
    /*private static final int TF_FIRST_ROW = 0;
    *///?}

    private static final String FILE_PREFIX = "file/";
    private static final int MAX_DEPTH = 8;
    private static final int ENTRY_HEIGHT = 36;
    private static final Comparator<String> NAME_ORDER = String.CASE_INSENSITIVE_ORDER.thenComparing(Comparator.naturalOrder());
    private static final SystemToast.SystemToastId MOVE_FAILED = new SystemToast.SystemToastId();

    private PackFolders() {
    }

    // Calls discover for every folder below root that isn't a pack itself
    public static void discover(Path root, Consumer<Path> discover) {
        discover(root, discover, 1);
    }

    private static void discover(Path folder, Consumer<Path> discover, int depth) {
        if (depth > MAX_DEPTH) {
            return;
        }
        try (DirectoryStream<Path> contents = Files.newDirectoryStream(folder)) {
            for (Path content : contents) {
                if (isFolder(content)) {
                    discover.accept(content);
                    discover(content, discover, depth + 1);
                }
            }
        } catch (IOException e) {
            TidyFolders.LOGGER.warn("Failed to list pack folders in {}", folder, e);
        }
    }

    /**
     * A folder is a directory that isn't a pack itself.
     */
    public static boolean isFolder(Path path) {
        return Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS) && !Files.exists(path.resolve("pack.mcmeta"));
    }

    // Calls watch for every folder vanilla doesn't watch, which is anything below the first level
    public static void watchFolders(Path packDir, Consumer<Path> watch) {
        if (!isResourcePackDirectory(packDir)) {
            return;
        }
        discover(packDir, folder -> {
            try (DirectoryStream<Path> contents = Files.newDirectoryStream(folder)) {
                for (Path content : contents) {
                    if (Files.isDirectory(content, LinkOption.NOFOLLOW_LINKS)) {
                        watch.accept(content);
                    }
                }
            } catch (IOException e) {
                TidyFolders.LOGGER.warn("Failed to list pack folders in {}", folder, e);
            }
        });
    }

    // Data pack folders are left alone, like when discovering packs
    public static boolean isResourcePackDirectory(Path path) {
        Path resourcePacks = Minecraft.getInstance().getResourcePackDirectory();
        return path.toAbsolutePath().normalize().equals(resourcePacks.toAbsolutePath().normalize());
    }

    public static PackLocationInfo locationInfo(PackLocationInfo info, Path root, Path content) {
        String path = root.relativize(content).toString().replace('\\', '/');
        if (path.equals(content.getFileName().toString())) {
            return info;
        }
        return new PackLocationInfo(FILE_PREFIX + path, info.title(), info.source(), info.knownPackInfo());
    }

    // Shows the packs of the open folder in the available list, with its subfolders above them
    public static void show(PackSelectionScreen screen, TransferableSelectionList list, String search, Stream<PackSelectionModel.Entry> entries, Consumer<Stream<PackSelectionModel.Entry>> update) {
        PackSelectionScreenAccessor accessor = (PackSelectionScreenAccessor) screen;
        if (list != accessor.tidyfolders$getAvailablePackList() || !isResourcePackDirectory(accessor.tidyfolders$getPackDir())) {
            update.accept(entries);
            return;
        }
        if (!search.isBlank()) {
            // Search finds packs in every folder (vanilla already matched them) and folders by name
            List<PackSelectionModel.Entry> found = entries.toList();
            update.accept(found.stream());
            showFoundFolders(screen, list, search, Stream.concat(found.stream(), accessor.tidyfolders$getModel().getSelected()).toList());
            return;
        }
        String folder = ((PackFolderScreen) screen).tidyfolders$getFolder();
        List<PackSelectionModel.Entry> available = entries.toList();
        update.accept(available.stream().filter(pack -> folderOf(pack).equals(folder)));

        // Every pack below each subfolder, in the order of the lists, so folders stay once all their packs are selected
        List<PackSelectionModel.Entry> packs = Stream.concat(available.stream(), accessor.tidyfolders$getModel().getSelected()).toList();
        Map<String, List<PackSelectionModel.Entry>> subfolders = new TreeMap<>(NAME_ORDER);
        Path packDir = accessor.tidyfolders$getPackDir();
        Path openDir = packDir.resolve(folder);
        // Empty folders show up too, so a new folder can be filled
        try (DirectoryStream<Path> contents = Files.newDirectoryStream(openDir)) {
            for (Path content : contents) {
                if (isFolder(content)) {
                    subfolders.put(content.getFileName().toString(), new ArrayList<>());
                }
            }
        } catch (IOException e) {
            TidyFolders.LOGGER.warn("Failed to list pack folders in {}", openDir, e);
        }
        for (PackSelectionModel.Entry pack : packs) {
            String packFolder = folderOf(pack);
            if (isInside(packFolder, folder)) {
                subfolders.computeIfAbsent(childName(packFolder, folder), name -> new ArrayList<>()).add(pack);
            }
        }
        List<LayoutElement> rows = ((AbstractSelectionListAccessor) list).tidyfolders$getChildren();
        // The first row is the header (before 1.21.9 the header isn't a row)
        int index = TF_FIRST_ROW;
        for (Map.Entry<String, List<PackSelectionModel.Entry>> subfolder : subfolders.entrySet()) {
            String path = join(folder, subfolder.getKey());
            Identifier icon = PackFolderIcons.get(packDir.resolve(path));
            PackFolderEntry entry = new PackFolderEntry(list, screen, path, subfolder.getKey(), icon, PackFolderMeta.color(packDir.resolve(path)), subfolder.getValue(), countFolders(packDir.resolve(path)));
            //? if >=1.21.9 {
            entry.setHeight(ENTRY_HEIGHT);
            rows.add(index++, entry);
            //?} else {
            /*((List) rows).add(index++, entry);
            *///?}
        }
        //? if >=1.21.9 {
        ((AbstractSelectionListAccessor) list).tidyfolders$repositionEntries();
        //?}
        list.refreshScrollAmount();
    }

    /**
     * Adds every folder whose name holds the search text above the found packs, nested folders included.
     */
    private static void showFoundFolders(PackSelectionScreen screen, TransferableSelectionList list, String search, List<PackSelectionModel.Entry> packs) {
        Path packDir = ((PackSelectionScreenAccessor) screen).tidyfolders$getPackDir();
        String needle = search.strip().toLowerCase(Locale.ROOT);
        List<String> found = new ArrayList<>();
        // Only goes through folders, never into packs
        discover(packDir, dir -> {
            if (dir.getFileName().toString().toLowerCase(Locale.ROOT).contains(needle)) {
                found.add(packDir.relativize(dir).toString().replace(dir.getFileSystem().getSeparator(), "/"));
            }
        });
        found.sort(NAME_ORDER);
        List<LayoutElement> rows = ((AbstractSelectionListAccessor) list).tidyfolders$getChildren();
        int index = TF_FIRST_ROW;
        for (String path : found) {
            List<PackSelectionModel.Entry> inside = packs.stream().filter(pack -> {
                String packFolder = folderOf(pack);
                return packFolder.equals(path) || packFolder.startsWith(path + "/");
            }).toList();
            Path dir = packDir.resolve(path);
            PackFolderEntry entry = new PackFolderEntry(list, screen, path, childName(path, parent(path)), PackFolderIcons.get(dir), PackFolderMeta.color(dir), inside, countFolders(dir));
            //? if >=1.21.9 {
            entry.setHeight(ENTRY_HEIGHT);
            rows.add(index++, entry);
            //?} else {
            /*((List) rows).add(index++, entry);
            *///?}
        }
        //? if >=1.21.9 {
        ((AbstractSelectionListAccessor) list).tidyfolders$repositionEntries();
        //?}
        list.refreshScrollAmount();
    }

    private static int countFolders(Path dir) {
        int count = 0;
        try (DirectoryStream<Path> contents = Files.newDirectoryStream(dir)) {
            for (Path content : contents) {
                if (isFolder(content)) {
                    count++;
                }
            }
        } catch (IOException e) {
            TidyFolders.LOGGER.warn("Failed to list pack folders in {}", dir, e);
        }
        return count;
    }

    public static boolean canSelectAny(List<PackSelectionModel.Entry> packs) {
        return packs.stream().anyMatch(PackFolders::canSelect);
    }

    // Incompatible packs need the vanilla confirmation, so they are left out
    private static boolean canSelect(PackSelectionModel.Entry pack) {
        return pack.canSelect() && pack.getCompatibility().isCompatible();
    }

    // Each pack goes to the top of the selected list, so going backwards keeps their order
    public static void selectAll(List<PackSelectionModel.Entry> packs) {
        for (PackSelectionModel.Entry pack : packs.reversed()) {
            if (canSelect(pack)) {
                pack.select();
            }
        }
    }

    public static void deselectAll(List<PackSelectionModel.Entry> packs) {
        for (PackSelectionModel.Entry pack : packs) {
            if (pack.canUnselect()) {
                pack.unselect();
            }
        }
    }

    // The open pack folder button and dropped packs use the open folder, or the pack directory once it is gone
    public static Path directory(Path packDir, String folder) {
        Path directory = packDir.resolve(folder);
        return Files.isDirectory(directory) ? directory : packDir;
    }

    public static void open(PackSelectionScreen screen, String folder) {
        ((PackFolderScreen) screen).tidyfolders$setFolder(folder);
        PackSelectionScreenAccessor accessor = (PackSelectionScreenAccessor) screen;
        // Opening a folder found by search shows the folder itself
        //? if >=1.21.9 {
        EditBox search = accessor.tidyfolders$getSearch();
        if (search != null && !search.getValue().isEmpty()) {
            search.setValue("");
        }
        accessor.tidyfolders$populateLists(null);
        //?} else {
        /*accessor.tidyfolders$populateLists();
        *///?}
        TransferableSelectionList available = accessor.tidyfolders$getAvailablePackList();
        if (available != null) {
            available.setScrollAmount(0.0);
        }
    }

    /**
     * The file or folder behind the entry selected in the available list, if it can be moved.
     */
    public static @Nullable Path selectedFile(PackSelectionScreen screen) {
        TransferableSelectionList available = ((PackSelectionScreenAccessor) screen).tidyfolders$getAvailablePackList();
        return available == null ? null : fileOf(screen, available.getSelected());
    }

    /**
     * The file or folder behind an entry of the available list, if it can be moved: a pack that is not enabled, or a
     * folder without enabled packs in it. Enabled packs are not moved, because moving changes their id and the game
     * would turn them off.
     */
    public static @Nullable Path fileOf(PackSelectionScreen screen, TransferableSelectionList.@Nullable Entry entry) {
        PackSelectionScreenAccessor accessor = (PackSelectionScreenAccessor) screen;
        Path packDir = accessor.tidyfolders$getPackDir().toAbsolutePath().normalize();
        String relative;
        if (entry instanceof PackFolderEntry folder) {
            String path = folder.getFolder();
            if (hasEnabledPacks(screen, path)) {
                return null;
            }
            relative = path;
        } else if (entry instanceof TransferableSelectionList.Entry pack && pack.getPackId().startsWith(FILE_PREFIX)) {
            relative = pack.getPackId().substring(FILE_PREFIX.length());
        } else {
            return null;
        }
        Path file = packDir.resolve(relative).normalize();
        return !file.equals(packDir) && file.startsWith(packDir) && Files.exists(file, LinkOption.NOFOLLOW_LINKS) ? file : null;
    }

    /**
     * Whether a folder or any folder inside it holds an enabled pack. Such folders are not moved, renamed or deleted.
     */
    public static boolean hasEnabledPacks(PackSelectionScreen screen, String folder) {
        return ((PackSelectionScreenAccessor) screen).tidyfolders$getModel().getSelected().map(PackFolders::folderOf)
                .anyMatch(inside -> inside.equals(folder) || inside.startsWith(folder + "/"));
    }

    /**
     * Renames a folder, never onto something that is already there.
     *
     * @return whether it was renamed
     */
    public static boolean rename(PackSelectionScreen screen, String folder, String name) {
        if (!isValidName(name) || hasEnabledPacks(screen, folder)) {
            return false;
        }
        Path dir = ((PackSelectionScreenAccessor) screen).tidyfolders$getPackDir().resolve(folder);
        Path target = dir.resolveSibling(name.strip());
        if (Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }
        try {
            Files.move(dir, target);
            return true;
        } catch (IOException e) {
            TidyFolders.LOGGER.warn("Failed to rename pack folder {} to {}", dir, name, e);
            return false;
        }
    }

    /**
     * Deletes a folder like the world and server screens do: what is inside goes to the parent folder first. Nothing is
     * deleted if something inside would replace a file of the parent folder; only the folder's own folder.json and icons
     * are deleted with it.
     *
     * @return whether it was deleted
     */
    public static boolean deleteFolder(PackSelectionScreen screen, String folder) {
        if (folder.isEmpty() || hasEnabledPacks(screen, folder)) {
            return false;
        }
        Path dir = ((PackSelectionScreenAccessor) screen).tidyfolders$getPackDir().resolve(folder);
        Path parentDir = dir.getParent();
        List<Path> contents;
        try (Stream<Path> list = Files.list(dir)) {
            contents = list.toList();
        } catch (IOException e) {
            TidyFolders.LOGGER.warn("Failed to list pack folder {}", dir, e);
            return false;
        }
        List<Path> moving = contents.stream().filter(content -> !PackFolderMeta.isMetaFile(content)).toList();
        if (moving.stream().anyMatch(content -> Files.exists(parentDir.resolve(content.getFileName().toString()), LinkOption.NOFOLLOW_LINKS))) {
            return false;
        }
        for (Path content : moving) {
            if (!move(content, parentDir)) {
                return false;
            }
        }
        try {
            for (Path content : contents) {
                if (PackFolderMeta.isMetaFile(content)) {
                    Files.deleteIfExists(content);
                }
            }
            Files.delete(dir);
            return true;
        } catch (IOException e) {
            TidyFolders.LOGGER.warn("Failed to delete pack folder {}", dir, e);
            return false;
        }
    }

    /**
     * Moves the selected pack or folder into a folder of the pack directory and reloads the lists.
     */
    public static void moveSelected(PackSelectionScreen screen, String targetFolder) {
        TransferableSelectionList available = ((PackSelectionScreenAccessor) screen).tidyfolders$getAvailablePackList();
        if (available != null) {
            moveEntry(screen, available.getSelected(), targetFolder);
        }
    }

    /**
     * Moves a pack or folder of the available list into a folder of the pack directory and reloads the lists.
     */
    public static void moveEntry(PackSelectionScreen screen, TransferableSelectionList.@Nullable Entry entry, String targetFolder) {
        Path file = fileOf(screen, entry);
        if (file == null) {
            return;
        }
        PackSelectionScreenAccessor accessor = (PackSelectionScreenAccessor) screen;
        if (!move(file, accessor.tidyfolders$getPackDir().resolve(targetFolder))) {
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.gui.toastManager().addToast(new SystemToast(MOVE_FAILED, Component.translatable("tidyfolders:pack.moveFailed"), Component.literal(file.getFileName().toString())));
        }
        accessor.tidyfolders$reload();
    }

    /**
     * Moves a file or folder into a directory, never replacing anything that is already there.
     *
     * @return whether it was moved
     */
    public static boolean move(Path source, Path targetDir) {
        Path target = targetDir.resolve(source.getFileName().toString()).toAbsolutePath().normalize();
        Path from = source.toAbsolutePath().normalize();
        if (target.equals(from) || target.startsWith(from) || !Files.isDirectory(targetDir) || Files.exists(target, LinkOption.NOFOLLOW_LINKS)) {
            return false;
        }
        try {
            // Without REPLACE_EXISTING this fails instead of overwriting, even if something appears in between
            Files.move(from, target);
            return true;
        } catch (FileAlreadyExistsException e) {
            return false;
        } catch (IOException e) {
            TidyFolders.LOGGER.warn("Failed to move pack {} to {}", from, targetDir, e);
            return false;
        }
    }

    /**
     * Creates a folder in the pack directory.
     *
     * @return whether it was created
     */
    public static boolean createFolder(Path parentDir, String name) {
        if (!isValidName(name)) {
            return false;
        }
        String cleaned = name.strip();
        try {
            Files.createDirectory(parentDir.resolve(cleaned));
            return true;
        } catch (IOException e) {
            TidyFolders.LOGGER.warn("Failed to create pack folder {} in {}", cleaned, parentDir, e);
            return false;
        }
    }

    /**
     * Whether a saved folder path still points to a folder inside the pack directory, with no way out of it.
     */
    public static boolean isSafeFolder(Path packDir, String folder) {
        if (folder.isEmpty() || folder.startsWith("/") || segments(folder).stream().anyMatch(name -> !isValidName(name))) {
            return false;
        }
        Path dir = packDir.resolve(folder).normalize();
        return dir.startsWith(packDir.normalize()) && isFolder(dir);
    }

    /**
     * Folder names can't be empty, contain path separators or be . and ..
     */
    public static boolean isValidName(String name) {
        String cleaned = name.strip();
        return !cleaned.isEmpty() && !cleaned.equals(".") && !cleaned.equals("..") && !cleaned.contains("/") && !cleaned.contains("\\");
    }

    public static String folderOf(PackSelectionModel.Entry pack) {
        return folderOf(pack.getId());
    }

    public static String folderOf(String id) {
        int slash = id.lastIndexOf('/');
        return id.startsWith(FILE_PREFIX) && slash > FILE_PREFIX.length() ? id.substring(FILE_PREFIX.length(), slash) : "";
    }

    public static boolean isInside(String folder, String parent) {
        return parent.isEmpty() ? !folder.isEmpty() : folder.startsWith(parent + "/");
    }

    public static String childName(String folder, String parent) {
        String rest = parent.isEmpty() ? folder : folder.substring(parent.length() + 1);
        int slash = rest.indexOf('/');
        return slash < 0 ? rest : rest.substring(0, slash);
    }

    public static String parent(String folder) {
        int slash = folder.lastIndexOf('/');
        return slash < 0 ? "" : folder.substring(0, slash);
    }

    public static String join(String parent, String name) {
        return parent.isEmpty() ? name : parent + "/" + name;
    }

    /**
     * The folder names of a path, for the path line above the lists.
     */
    public static List<String> segments(String folder) {
        return folder.isEmpty() ? List.of() : List.of(folder.split("/"));
    }
}
