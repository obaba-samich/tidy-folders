package io.github.obabasamich.tidyfolders.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.obabasamich.tidyfolders.FolderStore;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.api.EntryType;
import io.github.obabasamich.tidyfolders.gui.FolderColor;
import io.github.obabasamich.tidyfolders.gui.FolderStyle;
import io.github.obabasamich.tidyfolders.gui.AbstractSingleplayerEntry;
import io.github.obabasamich.tidyfolders.gui.SingleplayerFolderEntry;
import io.github.obabasamich.tidyfolders.gui.WorldListWidgetAccessor;
import io.github.obabasamich.tidyfolders.mixin.accessor.LevelVersionInvoker;
import io.github.obabasamich.tidyfolders.mixin.accessor.SelectWorldScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.LevelSummary;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

@Mixin(WorldSelectionList.class)
public abstract class WorldSelectionListMixin extends ObjectSelectionList<WorldSelectionList.Entry> implements WorldListWidgetAccessor {
    @Shadow
    @Final
    //? if >=1.21.9 {
    private Screen screen;
    //?} else {
    /*private net.minecraft.client.gui.screens.worldselection.SelectWorldScreen screen;
    *///?}
    @Shadow
    private CompletableFuture<List<LevelSummary>> pendingLevels;
    @Shadow
    private String filter;

    @Shadow
    protected abstract boolean filterAccepts(String search, LevelSummary summary);

    @Shadow
    protected abstract void notifyListUpdated();

    @Shadow
    public abstract void setSelected(@Nullable WorldSelectionList.Entry entry);

    /**
     * A completable future showing whether folders and worlds have been loaded.
     */
    @Unique
    private CompletableFuture<Void> tidyfolders_loadedFuture;
    /**
     * The root folder. Should contain all entries.
     */
    @Unique
    private final SingleplayerFolderEntry tidyfolders_rootFolder = new SingleplayerFolderEntry((SelectWorldScreen) screen, null, "root", null);
    /**
     * The current folder. Only entries in this folder will be displayed.
     */
    @Unique
    private SingleplayerFolderEntry tidyfolders_currentFolder = tidyfolders_rootFolder;
    /**
     * A sorted map of {@link WorldSelectionList.WorldListEntry} to {@link SingleplayerFolderEntry} used for searching worlds and quickly determining which folder a world is in.
     */
    @Unique
    private final SortedMap<WorldSelectionList.WorldListEntry, SingleplayerFolderEntry> tidyfolders_worlds = new TreeMap<>(Comparator.comparing(worldEntry -> ((WorldEntryAccessor) worldEntry).getSummary()));
    /**
     * @see io.github.obabasamich.tidyfolders.mixin.SelectWorldScreenMixin#tidyfolders_pathWidget
     */
    @SuppressWarnings("JavadocReference")
    @Unique
    private StringWidget tidyfolders_pathWidget;

    public WorldSelectionListMixin(Minecraft minecraftClient, int i, int j, int k, int l) {
        super(minecraftClient, i, j, k, l);
    }

    @Override
    public SingleplayerFolderEntry tidyfolders_getCurrentFolder() {
        return tidyfolders_currentFolder;
    }

    @Override
    public List<AbstractSingleplayerEntry> tidyfolders_getCurrentNonWorldEntries() {
        return tidyfolders_currentFolder.getNonWorldEntries();
    }

    @Override
    public List<WorldSelectionList.WorldListEntry> tidyfolders_getCurrentWorldEntries() {
        return tidyfolders_currentFolder.getWorldEntries();
    }

    @Override
    public SortedMap<WorldSelectionList.WorldListEntry, SingleplayerFolderEntry> tidyfolders_getWorlds() {
        return tidyfolders_worlds;
    }

    @Override
    public boolean tidyfolders_isRootFolder() {
        return tidyfolders_currentFolder == tidyfolders_rootFolder;
    }

    @Override
    public void tidyfolders_setPathWidget(StringWidget pathWidget) {
        tidyfolders_pathWidget = pathWidget;
        // The list may have changed folders before it got the widget (before 1.21.9 it is made before the header)
        tidyfolders_updateCurrentPath(filter);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tidyfolders_setCurrentFolder(@NotNull SingleplayerFolderEntry folderEntry) {
        tidyfolders_currentFolder = folderEntry;
        setSelected(null);
        // Opening a folder found by search shows the folder itself
        if (filter != null && !filter.isEmpty()) {
            ((SelectWorldScreenAccessor) screen).getSearchBox().setValue("");
        }
        tidyfolders_updateEntries();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean tidyfolders_setCurrentFolderToParent() {
        if (tidyfolders_currentFolder != tidyfolders_rootFolder) {
            SingleplayerFolderEntry oldCurrentFolder = tidyfolders_currentFolder;
            tidyfolders_setCurrentFolder(tidyfolders_currentFolder.getParent());
            setSelected(oldCurrentFolder);
            return true;
        }
        return false;
    }

    /**
     * Loads folders and worlds from the file, or from {@code oldWidget} when there is one, asynchronously after it finishes loading folders and worlds and sets {@link #tidyfolders_loadedFuture loadedFuture}.
     */
    // At RETURN, not after pendingLevels is set: Forge's Mixin only allows constructor injections at the end. Both loads run later on the client thread anyway.
    @Inject(method = "<init>", at = @At("RETURN"))
    // The constructor's arguments differ between versions; only the old list matters
    private void tidyfolders_loadOnInit(CallbackInfo ci, @Local(argsOnly = true) WorldSelectionList oldWidget) {
        if (oldWidget == null) {
            tidyfolders_loadFile(ci);
            return;
        }
        tidyfolders_loadedFuture = ((WorldSelectionListMixin) (Object) oldWidget).tidyfolders_loadedFuture.thenRunAsync(() -> {
            tidyfolders_worlds.clear();
            tidyfolders_fromFolder(tidyfolders_rootFolder, ((WorldSelectionListMixin) (Object) oldWidget).tidyfolders_rootFolder, ((WorldSelectionListMixin) (Object) oldWidget).tidyfolders_currentFolder);
            tidyfolders_pathWidget = ((WorldSelectionListMixin) (Object) oldWidget).tidyfolders_pathWidget;
            oldWidget.children().forEach(WorldSelectionList.Entry::close); // Manually close resources after returning to the SelectWorldScreen because some resources are left open by SelectWorldScreenMixin#preventCloseOnRemoved.
            tidyfolders_updateEntries();
            setSelected(null);
        }, minecraft);
    }

    /**
     * Loads and displays folders and worlds from {@code organizable_worlds.dat} and the vanilla level list asynchronously and sets {@link #tidyfolders_loadedFuture loadedFuture}. The vanilla level list stores the level summaries while {@code organizable_worlds.dat} stores the folder structure.
     */
    @Inject(method = "reloadWorldList", at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/worldselection/WorldSelectionList;pendingLevels:Ljava/util/concurrent/CompletableFuture;", opcode = Opcodes.PUTFIELD, ordinal = 0, shift = At.Shift.AFTER))
    public void tidyfolders_loadFile(CallbackInfo ci) {
        tidyfolders_rootFolder.getNonWorldEntries().clear();
        tidyfolders_rootFolder.getWorldEntries().clear();
        tidyfolders_loadedFuture = pendingLevels.thenAcceptAsync(levels -> {
            try {
                tidyfolders_fromNbtAndUpdate(FolderStore.read(minecraft.gameDirectory.toPath(), FolderStore.WORLDS), levels);
            } catch (Exception e) {
                TidyFolders.LOGGER.error("Couldn't load world and folder list", e);
            }
        }, minecraft);
    }

    /**
     * Loads and displays folders and worlds from {@code organizable_worlds.dat} and the vanilla level list.
     *
     * @param nbtCompound the NBT compound to read from
     * @param levels      the level list containing all the {@link LevelSummary}
     */
    @Unique
    private void tidyfolders_fromNbtAndUpdate(CompoundTag nbtCompound, List<LevelSummary> levels) {
        levels = new ArrayList<>(levels);
        if (nbtCompound != null) {
            tidyfolders_fromNbt(tidyfolders_rootFolder, nbtCompound, levels);
        }
        for (LevelSummary levelSummary : levels) {
            WorldSelectionList.WorldListEntry worldEntry = ((WorldSelectionList) (Object) this).new WorldListEntry((WorldSelectionList) (Object) this, levelSummary);
            tidyfolders_worlds.put(worldEntry, tidyfolders_currentFolder);
            tidyfolders_currentFolder.getWorldEntries().add(worldEntry);
        }
        TidyFolders.sortWorldEntries(tidyfolders_currentFolder.getWorldEntries());
        tidyfolders_updateEntries();
        setSelected(null);
    }

    /**
     * Reads the folders and worlds from {@code nbtCompound} and the vanilla level list and adds them to {@code folder}.
     *
     * @param folder      the folder to add the entries to
     * @param nbtCompound the NBT compound to read from
     * @param levels      the level list containing all the {@link LevelSummary}
     */
    @Unique
    private void tidyfolders_fromNbt(SingleplayerFolderEntry folder, CompoundTag nbtCompound, List<LevelSummary> levels) {
        ListTag nbtList = nbtCompound.getListOrEmpty("entries");
        folder.getWorldEntries().clear();
        folder.getNonWorldEntries().clear();
        for (int i = 0; i < nbtList.size(); i++) {
            CompoundTag nbtEntry = nbtList.getCompoundOrEmpty(i);
            TidyFolders.updateEntryNbt(nbtEntry, false);
            String type = nbtEntry.getStringOr("type", "");
            switch (type) {
                case "minecraft:world" -> {
                    //? if >=26.1 {
                    int index = Collections.binarySearch(levels, new LevelSummary(null, LevelVersionInvoker.create(0, nbtEntry.getLongOr("lastPlayed", 0), null, 0, null, false), nbtEntry.getStringOr("name", ""), false, false, false, false, null));
                    //?} else {
                    /*int index = Collections.binarySearch(levels, new LevelSummary(null, LevelVersionInvoker.create(0, nbtEntry.getLongOr("lastPlayed", 0), null, 0, null, false), nbtEntry.getStringOr("name", ""), false, false, false, null));
                    *///?}
                    if (index < 0) {
                        // Played without the mod, the last played time no longer matches; the world's folder name is unique
                        index = tidyfolders_indexOfLevel(levels, nbtEntry.getStringOr("name", ""));
                    }
                    if (index >= 0) {
                        WorldSelectionList.WorldListEntry worldEntry = ((WorldSelectionList) (Object) this).new WorldListEntry((WorldSelectionList) (Object) this, levels.get(index));
                        tidyfolders_worlds.put(worldEntry, folder);
                        folder.getWorldEntries().add(worldEntry);
                        levels.remove(index);
                    }
                }
                case TidyFolders.LEGACY_NAMESPACE + ":folder" -> {
                    SingleplayerFolderEntry folderEntry = (SingleplayerFolderEntry) EntryType.get(Identifier.parse(type)).singleplayerEntry((SelectWorldScreen) screen, folder, nbtEntry.getStringOr("name", ""), TidyFolders.readCustomIcon(nbtEntry));
                    folderEntry.setColor(nbtEntry.getIntOr("color", FolderColor.NONE));
                    if (nbtEntry.getBooleanOr("current", false) && TidyFolders.getInstance().options.rememberFolder.get()) {
                        tidyfolders_currentFolder = folderEntry;
                    }
                    tidyfolders_fromNbt(folderEntry, nbtEntry, levels);
                    folder.getNonWorldEntries().add(folderEntry);
                }
                default -> {
                    AbstractSingleplayerEntry entry = EntryType.get(Identifier.parse(type)).singleplayerEntry((SelectWorldScreen) screen, folder, nbtEntry.getStringOr("name", ""), TidyFolders.readCustomIcon(nbtEntry));
                    entry.setColor(nbtEntry.getIntOr("color", FolderColor.NONE));
                    folder.getNonWorldEntries().add(entry);
                }
            }
        }
    }

    /**
     * Reads the folders and worlds from {@code oldFolder} and adds them to {@code newFolder}.
     *
     * @param newFolder        the new folder to add the entries to
     * @param oldFolder        the old folder to read from
     * @param oldCurrentFolder the old current folder to set the new current folder
     */
    @Unique
    private void tidyfolders_fromFolder(SingleplayerFolderEntry newFolder, SingleplayerFolderEntry oldFolder, SingleplayerFolderEntry oldCurrentFolder) {
        newFolder.getWorldEntries().clear();
        newFolder.getNonWorldEntries().clear();
        for (WorldSelectionList.WorldListEntry oldWorldEntry : oldFolder.getWorldEntries()) {
            WorldSelectionList.WorldListEntry newWorldEntry = ((WorldSelectionList) (Object) this).new WorldListEntry((WorldSelectionList) (Object) this, ((WorldEntryAccessor) oldWorldEntry).getSummary());
            tidyfolders_worlds.put(newWorldEntry, newFolder);
            newFolder.getWorldEntries().add(newWorldEntry);
        }
        for (AbstractSingleplayerEntry oldNonWorldEntry : oldFolder.getNonWorldEntries()) {
            if (oldNonWorldEntry instanceof SingleplayerFolderEntry oldFolderEntry) {
                SingleplayerFolderEntry newFolderEntry = (SingleplayerFolderEntry) oldFolderEntry.getType().singleplayerEntry((SelectWorldScreen) screen, newFolder, oldNonWorldEntry.getName(), TidyFolders.copyCustomIcon(oldNonWorldEntry.getCustomIconTexture()));
                newFolderEntry.setColor(oldFolderEntry.getColor());
                tidyfolders_fromFolder(newFolderEntry, oldFolderEntry, oldCurrentFolder);
                newFolder.getNonWorldEntries().add(newFolderEntry);
            } else {
                AbstractSingleplayerEntry newEntry = oldNonWorldEntry.getType().singleplayerEntry((SelectWorldScreen) screen, newFolder, oldNonWorldEntry.getName(), TidyFolders.copyCustomIcon(oldNonWorldEntry.getCustomIconTexture()));
                newEntry.setColor(oldNonWorldEntry.getColor());
                newFolder.getNonWorldEntries().add(newEntry);
            }
        }
        if (oldCurrentFolder == oldFolder) {
            tidyfolders_currentFolder = newFolder;
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tidyfolders_updateAndSave() {
        tidyfolders_updateEntries();
        tidyfolders_saveFile();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tidyfolders_saveFile() {
        try {
            CompoundTag nbtCompound = tidyfolders_toNbt(tidyfolders_rootFolder);
            FolderStore.write(minecraft.gameDirectory.toPath(), FolderStore.WORLDS, nbtCompound);
        } catch (Exception e) {
            TidyFolders.LOGGER.error("Couldn't save world and folder list", e);
        }
    }

    /**
     * Writes the entries in {@code folder} to a NBT compound.
     *
     * @param folder the folder to read from
     * @return the NBT compound with the entries
     */
    @Unique
    private CompoundTag tidyfolders_toNbt(SingleplayerFolderEntry folder) {
        ListTag nbtList = new ListTag();
        for (AbstractSingleplayerEntry nonWorldEntry : folder.getNonWorldEntries()) {
            CompoundTag nbtEntry = new CompoundTag();
            if (nonWorldEntry instanceof SingleplayerFolderEntry folderEntry) {
                nbtEntry = tidyfolders_toNbt(folderEntry);
                if (nonWorldEntry == tidyfolders_currentFolder) {
                    nbtEntry.putBoolean("current", true);
                }
            }
            nbtEntry.putString("type", nonWorldEntry.getType().id().toString());
            nbtEntry.putString("name", nonWorldEntry.getName());
            TidyFolders.writeCustomIcon(nbtEntry, nonWorldEntry.getCustomIconTexture());
            if (nonWorldEntry.getColor() != FolderColor.NONE) {
                nbtEntry.putInt("color", nonWorldEntry.getColor());
            }
            nbtList.add(nbtEntry);
        }
        for (WorldSelectionList.WorldListEntry worldEntry : folder.getWorldEntries()) {
            CompoundTag nbtEntry = new CompoundTag();
            nbtEntry.putString("type", "minecraft:world");
            LevelSummary level = ((WorldEntryAccessor) worldEntry).getSummary();
            nbtEntry.putString("name", level.getLevelId());
            nbtEntry.putLong("lastPlayed", level.getLastPlayed());
            nbtList.add(nbtEntry);
        }
        CompoundTag nbtCompound = new CompoundTag();
        nbtCompound.put("entries", nbtList);
        return nbtCompound;
    }

    /**
     * Updates the displayed entries with specified search string.
     */
    @Inject(method = "fillLevels", at = @At("HEAD"), cancellable = true)
    private void tidyfolders_show(String search, List<LevelSummary> summaries, CallbackInfo ci) {
        tidyfolders_updateEntries(search);
        ci.cancel();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tidyfolders_swapEntries(int i, int j) {
        if (filter != null && !filter.isEmpty()) {
            return;
        }
        Collections.swap(tidyfolders_currentFolder.getNonWorldEntries(), i, j);
        tidyfolders_updateAndSave();
        setSelected(children().get(j));
        scrollToEntry(getSelected());
    }

    /**
     * Updates the displayed entries with the stored search string.
     */
    @Unique
    private void tidyfolders_updateEntries() {
        tidyfolders_updateEntries(filter);
    }

    /**
     * Clears the displayed entries, sets {@link #tidyfolders_currentFolder currentFolder} to the folder that the selected entry is in if {@code search} is empty and the selected entry is a world entry, and displays all entries in {@link #tidyfolders_currentFolder currentFolder} or all entries in {@link #tidyfolders_worlds worlds} with the search filter applied if it is not empty.
     */
    @Unique
    private void tidyfolders_updateEntries(String search) {
        // Save the selected entry because clear entries sets selected to null
        WorldSelectionList.Entry selected = getSelected();
        super.clearEntries(); // Call clear entries on super to prevent closing entries

        if (search.isEmpty()) {
            if (selected instanceof WorldSelectionList.WorldListEntry worldEntry) {
                SingleplayerFolderEntry folderEntry = tidyfolders_worlds.get(worldEntry);
                if (folderEntry != null) {
                    tidyfolders_currentFolder = folderEntry;
                    ((SelectWorldScreen) screen).updateButtonStatus(null);
                }
            }
            tidyfolders_currentFolder.getNonWorldEntries().forEach(this::addEntry);
            tidyfolders_currentFolder.getWorldEntries().forEach(this::addEntry);
        } else {
            search = search.toLowerCase(Locale.ROOT);
            // Folders in every folder whose name holds the search, then the worlds that match
            tidyfolders_addFoundFolders(tidyfolders_rootFolder, search);
            for (WorldSelectionList.WorldListEntry entry : tidyfolders_worlds.keySet()) {
                if (filterAccepts(search, ((WorldEntryAccessor) entry).getSummary())) {
                    addEntry(entry);
                }
            }
        }

        if (selected == null) {
            setScrollAmount(0);
        } else if (children().contains(selected)) {
            setSelected(selected);
            scrollToEntry(selected);
        }
        // Buttons follow the search: found folders can only be opened. Not while the screen is still being built.
        if (!search.equals(tidyfolders_lastSearch)) {
            tidyfolders_lastSearch = search;
            ((SelectWorldScreen) screen).updateButtonStatus(getSelected() instanceof WorldSelectionList.WorldListEntry world ? ((WorldEntryAccessor) world).getSummary() : null);
        }
        tidyfolders_updateCurrentPath(search);
        notifyListUpdated();
    }

    @Unique
    private String tidyfolders_lastSearch = "";

    @Unique
    private static int tidyfolders_indexOfLevel(List<LevelSummary> levels, String levelId) {
        for (int i = 0; i < levels.size(); i++) {
            if (levels.get(i).getLevelId().equals(levelId)) {
                return i;
            }
        }
        return -1;
    }

    @Unique
    private void tidyfolders_addFoundFolders(SingleplayerFolderEntry folder, String search) {
        for (AbstractSingleplayerEntry entry : folder.getNonWorldEntries()) {
            if (entry instanceof SingleplayerFolderEntry inner) {
                if (inner.getName().toLowerCase(Locale.ROOT).contains(search)) {
                    addEntry(inner);
                }
                tidyfolders_addFoundFolders(inner, search);
            }
        }
    }

    /**
     * Updates the path of {@link #tidyfolders_currentFolder currentFolder}.
     */
    @Unique
    public void tidyfolders_updateCurrentPath(String search) {
        if (tidyfolders_pathWidget == null) {
            return;
        }
        // Update the path widget to search results if searching
        if (!search.isEmpty()) {
            tidyfolders_pathWidget.setMessage(Component.translatable("debug.options.search").withColor(0xFFA0A0A0));
            // Before 1.21.9 the path spans the screen and needs no new layout
            //? if >=1.21.9 {
            ((SelectWorldScreenAccessor) screen).invokeRepositionElements();
            //?}
            return;
        }
        // Update the path widget to the full path if not searching
        List<String> path = new ArrayList<>();
        SingleplayerFolderEntry folder = tidyfolders_currentFolder;
        while (folder.getParent() != null) {
            path.add(folder.getName());
            folder = folder.getParent();
        }
        Collections.reverse(path);
        tidyfolders_pathWidget.setMessage(FolderStyle.path(path));
        // Before 1.21.9 the path spans the screen and needs no new layout
        //? if >=1.21.9 {
        ((SelectWorldScreenAccessor) screen).invokeRepositionElements();
        //?}
    }

    @Mixin(WorldSelectionList.WorldListEntry.class)
    public interface WorldEntryAccessor {
        @Accessor
        LevelSummary getSummary();

        @Accessor
        FaviconTexture getIcon();
    }
}
