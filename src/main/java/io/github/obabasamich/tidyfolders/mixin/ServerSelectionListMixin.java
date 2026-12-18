package io.github.obabasamich.tidyfolders.mixin;

import io.github.obabasamich.tidyfolders.FolderStore;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.api.EntryType;
import io.github.obabasamich.tidyfolders.compatibility.Compatibility;
import io.github.obabasamich.tidyfolders.gui.FolderColor;
import io.github.obabasamich.tidyfolders.gui.FolderStyle;
import io.github.obabasamich.tidyfolders.gui.AbstractMultiplayerEntry;
import io.github.obabasamich.tidyfolders.gui.MultiplayerFolderEntry;
import io.github.obabasamich.tidyfolders.gui.MultiplayerServerListWidgetAccessor;
import io.github.obabasamich.tidyfolders.mixin.accessor.JoinMultiplayerScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import org.jspecify.annotations.Nullable;
import java.util.Locale;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.FaviconTexture;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Mixin(ServerSelectionList.class)
public abstract class ServerSelectionListMixin extends ObjectSelectionList<ServerSelectionList.Entry> implements MultiplayerServerListWidgetAccessor {
    @Shadow
    @Final
    private JoinMultiplayerScreen screen;
    @Shadow
    @Final
    private List<ServerSelectionList.OnlineServerEntry> onlineServers;
    @Shadow
    @Final
    private ServerSelectionList.Entry lanHeader;
    @Shadow
    @Final
    private List<ServerSelectionList.NetworkServerEntry> networkServers;

    @Shadow
    protected abstract void refreshEntries();

    /**
     * A comparator used to sort and search for server entries by address and then name.
     */
    @Unique
    private static final Comparator<ServerSelectionList.OnlineServerEntry> serverEntryComparator = Comparator.comparing((ServerSelectionList.OnlineServerEntry entry) -> entry.getServerData().ip).thenComparing(entry -> entry.getServerData().name);

    /**
     * The root folder. Should contain all entries.
     */
    @Unique
    @NotNull
    private final MultiplayerFolderEntry tidyfolders_rootFolder = new MultiplayerFolderEntry(screen, null, "root", null);
    /**
     * The current folder. Only entries in this folder will be displayed.
     */
    @Unique
    @NotNull
    private MultiplayerFolderEntry tidyfolders_currentFolder = tidyfolders_rootFolder;
    /**
     * @see io.github.obabasamich.tidyfolders.mixin.JoinMultiplayerScreenMixin#tidyfolders_pathWidget
     */
    @SuppressWarnings("JavadocReference")
    @Unique
    private StringWidget tidyfolders_pathWidget;
    @Unique
    private @Nullable EditBox tidyfolders_searchBox;

    public ServerSelectionListMixin(Minecraft minecraftClient, int i, int j, int k, int l) {
        super(minecraftClient, i, j, k, l);
    }

    @Override
    public MultiplayerFolderEntry tidyfolders_getCurrentFolder() {
        return tidyfolders_currentFolder;
    }

    @Override
    public List<ServerSelectionList.Entry> tidyfolders_getCurrentEntries() {
        return tidyfolders_currentFolder.getEntries();
    }

    @Override
    public boolean tidyfolders_isRootFolder() {
        return tidyfolders_currentFolder == tidyfolders_rootFolder;
    }

    @Override
    public void tidyfolders_setPathWidget(StringWidget pathWidget) {
        tidyfolders_pathWidget = pathWidget;
        // The list may have changed folders before it got the widget (before 1.21.9 it is made before the header)
        tidyfolders_updateCurrentPath();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tidyfolders_setCurrentFolder(@NotNull MultiplayerFolderEntry folderEntry) {
        tidyfolders_currentFolder = folderEntry;
        setSelected(null);
        // Opening a folder found by search shows the folder itself
        if (tidyfolders_isSearching()) {
            tidyfolders_searchBox.setValue("");
        }
        refreshEntries();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean tidyfolders_setCurrentFolderToParent() {
        if (tidyfolders_currentFolder != tidyfolders_rootFolder) {
            MultiplayerFolderEntry oldCurrentFolder = tidyfolders_currentFolder;
            tidyfolders_setCurrentFolder(tidyfolders_currentFolder.getParent());
            setSelected(oldCurrentFolder);
            return true;
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tidyfolders_loadFile() {
        try {
            CompoundTag nbtCompound = FolderStore.read(minecraft.gameDirectory.toPath(), FolderStore.SERVERS);
            List<ServerSelectionList.OnlineServerEntry> serversSorted = new ArrayList<>(onlineServers);
            serversSorted.sort(serverEntryComparator);
            if (nbtCompound != null) {
                tidyfolders_fromNbt(tidyfolders_rootFolder, nbtCompound, serversSorted);
            }
            for (ServerSelectionList.OnlineServerEntry serverEntry : onlineServers) {
                if (serversSorted.contains(serverEntry)) {
                    tidyfolders_currentFolder.getEntries().add(serverEntry);
                }
            }
            refreshEntries();
        } catch (Exception e) {
            TidyFolders.LOGGER.error("Couldn't load server and folder list", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tidyfolders_saveFile() {
        try {
            CompoundTag nbtCompound = tidyfolders_toNbt(tidyfolders_rootFolder);
            FolderStore.write(minecraft.gameDirectory.toPath(), FolderStore.SERVERS, nbtCompound);
        } catch (Exception e) {
            TidyFolders.LOGGER.error("Couldn't save server and folder list", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tidyfolders_updateAndSave() {
        refreshEntries();
        tidyfolders_saveFile();
    }

    /**
     * Reads the folders and servers from {@code nbtCompound} and the vanilla server list and adds them to {@code folder}.
     *
     * @param folder      the folder to add the entries to
     * @param nbtCompound the NBT compound to read from
     */
    @Unique
    private void tidyfolders_fromNbt(MultiplayerFolderEntry folder, CompoundTag nbtCompound, List<ServerSelectionList.OnlineServerEntry> serversSorted) {
        ListTag nbtList = nbtCompound.getListOrEmpty("entries");
        folder.getEntries().clear();
        for (int i = 0; i < nbtList.size(); i++) {
            CompoundTag nbtEntry = nbtList.getCompoundOrEmpty(i);
            TidyFolders.updateEntryNbt(nbtEntry, true);
            String type = nbtEntry.getStringOr("type", "");
            switch (type) {
                case "minecraft:server" -> {
                    if (!nbtEntry.getBooleanOr("hidden", false)) {
                        int index = Collections.binarySearch(serversSorted, ServerEntryAccessor.create((ServerSelectionList) (Object) this, screen, new ServerData(nbtEntry.getStringOr("name", ""), nbtEntry.getStringOr("ip", ""), null)), serverEntryComparator);
                        if (index < 0) {
                            // Renamed without the mod: the address still matches. Moved to a new address: the name does.
                            index = tidyfolders_indexOfServer(serversSorted, server -> server.ip.equals(nbtEntry.getStringOr("ip", "")));
                        }
                        if (index < 0) {
                            index = tidyfolders_indexOfServer(serversSorted, server -> server.name.equals(nbtEntry.getStringOr("name", "")));
                        }
                        if (index >= 0) {
                            folder.getEntries().add(serversSorted.remove(index));
                        }
                    }
                }
                case TidyFolders.LEGACY_NAMESPACE + ":folder" -> {
                    MultiplayerFolderEntry folderEntry = (MultiplayerFolderEntry) EntryType.get(Identifier.parse(type)).multiplayerEntry(screen, folder, nbtEntry.getStringOr("name", ""), TidyFolders.readCustomIcon(nbtEntry));
                    folderEntry.setColor(nbtEntry.getIntOr("color", FolderColor.NONE));
                    if (nbtEntry.getBooleanOr("current", false) && TidyFolders.getInstance().options.rememberFolder.get()) {
                        tidyfolders_currentFolder = folderEntry;
                    }
                    tidyfolders_fromNbt(folderEntry, nbtEntry, serversSorted);
                    folder.getEntries().add(folderEntry);
                }
                default -> {
                    AbstractMultiplayerEntry entry = EntryType.get(Identifier.parse(type)).multiplayerEntry(screen, folder, nbtEntry.getStringOr("name", ""), TidyFolders.readCustomIcon(nbtEntry));
                    entry.setColor(nbtEntry.getIntOr("color", FolderColor.NONE));
                    folder.getEntries().add(entry);
                }
            }
        }
    }

    /**
     * Writes the entries in {@code folder} to a NBT compound.
     *
     * @param folder the folder to read from
     * @return the NBT compound with the entries
     */
    @Unique
    private CompoundTag tidyfolders_toNbt(MultiplayerFolderEntry folder) {
        ListTag nbtList = new ListTag();
        for (ServerSelectionList.Entry entry : folder.getEntries()) {
            if (entry instanceof ServerSelectionList.OnlineServerEntry serverEntry) {
                CompoundTag nbtEntry = new CompoundTag();
                nbtEntry.putString("type", "minecraft:server");
                nbtEntry.putString("ip", serverEntry.getServerData().ip);
                nbtEntry.putString("name", serverEntry.getServerData().name);
                nbtEntry.putBoolean("hidden", false);
                nbtList.add(nbtEntry);
            } else if (entry instanceof AbstractMultiplayerEntry nonServerEntry) {
                CompoundTag nbtEntry = new CompoundTag();
                if (nonServerEntry instanceof MultiplayerFolderEntry folderEntry) {
                    nbtEntry = tidyfolders_toNbt(folderEntry);
                    if (folderEntry == tidyfolders_currentFolder) {
                        nbtEntry.putBoolean("current", true);
                    }
                }
                nbtEntry.putString("type", nonServerEntry.getType().id().toString());
                nbtEntry.putString("name", nonServerEntry.getName());
                TidyFolders.writeCustomIcon(nbtEntry, nonServerEntry.getCustomIconTexture());
                if (nonServerEntry.getColor() != FolderColor.NONE) {
                    nbtEntry.putInt("color", nonServerEntry.getColor());
                }
                nbtList.add(nbtEntry);
            }
        }
        CompoundTag nbtCompound = new CompoundTag();
        nbtCompound.put("entries", nbtList);
        return nbtCompound;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void tidyfolders_swapEntries(int i, int j) {
        if (tidyfolders_isSearching()) {
            return;
        }
        Collections.swap(tidyfolders_currentFolder.getEntries(), i, j);
        tidyfolders_updateAndSave();
        setSelected(children().get(j));
        scrollToEntry(getSelected());
    }

    /**
     * Clears the displayed entries and displays all entries in {@link #tidyfolders_currentFolder}, {@link #lanHeader}, and {@link #networkServers}.
     */
    @Inject(method = "refreshEntries", at = @At(value = "HEAD"), cancellable = true)
    private void tidyfolders_updateEntries(CallbackInfo ci) {
        if (Compatibility.essential_preventMultiplayerFeatures()) {
            return;
        }
        clearEntries();
        if (tidyfolders_isSearching()) {
            String search = tidyfolders_searchBox.getValue().strip().toLowerCase(Locale.ROOT);
            List<ServerSelectionList.Entry> servers = new ArrayList<>();
            tidyfolders_addFound(tidyfolders_rootFolder, search, servers);
            servers.forEach(this::addEntry);
        } else {
            tidyfolders_currentFolder.getEntries().forEach(this::addEntry);
            addEntry(lanHeader);
            networkServers.forEach(this::addEntry);
        }
        if (getSelected() == null) {
            setScrollAmount(0);
        }
        tidyfolders_updateCurrentPath();
        ci.cancel();
    }

    /**
     * Adds the folders found in {@code folder} and every folder inside it, and collects the servers found in
     * {@code servers}, so folders come first like in the world search.
     */
    @Unique
    private void tidyfolders_addFound(MultiplayerFolderEntry folder, String search, List<ServerSelectionList.Entry> servers) {
        for (ServerSelectionList.Entry entry : folder.getEntries()) {
            if (entry instanceof MultiplayerFolderEntry inner) {
                if (inner.getName().toLowerCase(Locale.ROOT).contains(search)) {
                    addEntry(inner);
                }
                tidyfolders_addFound(inner, search, servers);
            } else if (entry instanceof ServerSelectionList.OnlineServerEntry server
                    && (server.getServerData().name.toLowerCase(Locale.ROOT).contains(search) || server.getServerData().ip.toLowerCase(Locale.ROOT).contains(search))) {
                servers.add(server);
            }
        }
    }

    /**
     * The one server left over with a matching address or name. Two or more matching would be a guess, which could
     * swap servers between folders, so they are left in the open folder instead.
     */
    @Unique
    private static int tidyfolders_indexOfServer(List<ServerSelectionList.OnlineServerEntry> servers, java.util.function.Predicate<ServerData> matches) {
        int found = -1;
        for (int i = 0; i < servers.size(); i++) {
            if (matches.test(servers.get(i).getServerData())) {
                if (found >= 0) {
                    return -1;
                }
                found = i;
            }
        }
        return found;
    }

    @Override
    public void tidyfolders_setSearchBox(EditBox searchBox) {
        tidyfolders_searchBox = searchBox;
    }

    @Override
    public void tidyfolders_refresh() {
        refreshEntries();
    }

    @Override
    public boolean tidyfolders_isSearching() {
        return tidyfolders_searchBox != null && !tidyfolders_searchBox.getValue().isBlank();
    }

    /**
     * Updates the path of {@link #tidyfolders_currentFolder currentFolder}.
     */
    @Unique
    private void tidyfolders_updateCurrentPath() {
        if (tidyfolders_pathWidget == null) {
            return;
        }
        if (tidyfolders_isSearching()) {
            tidyfolders_pathWidget.setMessage(Component.translatable("debug.options.search").withColor(0xFFA0A0A0));
            //? if >=1.21.9 {
            ((JoinMultiplayerScreenAccessor) screen).getLayout().arrangeElements();
            //?}
            return;
        }
        List<String> path = new ArrayList<>();
        MultiplayerFolderEntry folder = tidyfolders_currentFolder;
        while (folder.getParent() != null) {
            path.add(folder.getName());
            folder = folder.getParent();
        }
        Collections.reverse(path);
        tidyfolders_pathWidget.setMessage(FolderStyle.path(path));
        //? if >=1.21.9 {
        ((JoinMultiplayerScreenAccessor) screen).getLayout().arrangeElements(); // Only refresh the layout positions instead of calling MultiplayerScreen#refreshWidgetPositions to avoid activating other mixins to prevent NPEs as this can run before all buttons are initialized.
        //?}
    }

    @Mixin(ServerSelectionList.OnlineServerEntry.class)
    public interface ServerEntryAccessor {
        @Accessor
        FaviconTexture getIcon();

        @Accessor
        byte[] getLastIconBytes();

        @Accessor
        void setLastIconBytes(byte[] favicon);

        @SuppressWarnings("unused")
        @Invoker("<init>")
        static ServerSelectionList.OnlineServerEntry create(ServerSelectionList serverListWidget, JoinMultiplayerScreen screen, ServerData server) {
            throw new IllegalStateException("Mixin invoker failed to apply");
        }

        @Invoker
        void invokeRefreshStatus();

        @Invoker
        boolean invokeUploadServerIcon(byte[] favicon);
    }
}
