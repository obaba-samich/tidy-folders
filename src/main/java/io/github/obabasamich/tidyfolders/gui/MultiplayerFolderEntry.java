package io.github.obabasamich.tidyfolders.gui;

import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.api.EntryType;
import io.github.obabasamich.tidyfolders.mixin.ServerSelectionListMixin;
import io.github.obabasamich.tidyfolders.mixin.accessor.JoinMultiplayerScreenAccessor;
import io.github.obabasamich.tidyfolders.mixin.accessor.ServerSelectionListAccessor;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.ServerSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
import net.minecraft.server.network.EventLoopGroupHolder;
//?}
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MultiplayerFolderEntry extends AbstractMultiplayerEntry implements AbstractFolderEntry<ServerSelectionList, ServerSelectionList.Entry> {
    /**
     * All entries in this folder.
     */
    @NotNull
    private final List<ServerSelectionList.Entry> entries;
    /**
     * This button moves the selected entry into this folder.
     */
    private final Button buttonMoveInto;

    public MultiplayerFolderEntry(@NotNull JoinMultiplayerScreen screen, @Nullable MultiplayerFolderEntry parent) {
        this(screen, parent, I18n.get("tidyfolders:entry.new", EntryType.FOLDER.text().getString()), null);
    }

    public MultiplayerFolderEntry(@NotNull JoinMultiplayerScreen screen, @Nullable MultiplayerFolderEntry parent, @NotNull String name, @Nullable NativeImage customIconImage) {
        this(screen, parent, name, customIconImage, new ArrayList<>());
    }

    public MultiplayerFolderEntry(@NotNull JoinMultiplayerScreen screen, @Nullable MultiplayerFolderEntry parent, @NotNull String name, @Nullable NativeImage customIconImage, @NotNull List<ServerSelectionList.Entry> entries) {
        super(screen, parent, EntryType.FOLDER, name, customIconImage);
        this.entries = entries;
        buttonMoveInto = Button.builder(Component.nullToEmpty("+"), unused -> {
            ServerSelectionList serverListWidget = ((JoinMultiplayerScreenAccessor) screen).getServerSelectionList();
            ServerSelectionList.Entry entry = serverListWidget.getSelected();
            if (entry != null) {
                if (entry instanceof AbstractMultiplayerEntry nonServerEntry) {
                    nonServerEntry.parent = this;
                }
                entries.add(entry);
                ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_getCurrentEntries().remove(entry);
                ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_updateAndSave();
            }
        }).width(20).tooltip(TidyFolders.MOVE_ENTRY_INTO_TOOLTIP).build();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public @NotNull List<ServerSelectionList.Entry> getEntries() {
        return entries;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Button getButtonMoveInto() {
        return buttonMoveInto;
    }

    @Override
    public void entrySelectionConfirmed(ServerSelectionList serverListWidget) {
        super.entrySelectionConfirmed(serverListWidget);
        ((MultiplayerServerListWidgetAccessor) serverListWidget).tidyfolders_setCurrentFolder(this);
    }

    /// @see ServerSelectionList.OnlineServerEntry#extractContent(GuiGraphicsExtractor, int, int, boolean, float)
    @Override
    public void draw(GuiGraphicsExtractor context, int index, int y, int x, int mouseX, int mouseY, boolean hovered, float tickDelta, String name, int listSize) {
        AbstractFolderEntry.super.draw(context, index, y, x, mouseX, mouseY, hovered, tickDelta, name, listSize);

        // Ping servers inside folders similar to ServerSelectionList.OnlineServerEntry#extractContent
        for (ServerSelectionList.Entry entry : entries) {
            if (!(entry instanceof ServerSelectionList.OnlineServerEntry serverEntry)) continue;
            ServerData server = serverEntry.getServerData();

            if (server.state() == ServerData.State.INITIAL) {
                server.setState(ServerData.State.PINGING);
                server.motd = CommonComponents.EMPTY;
                server.status = CommonComponents.EMPTY;
                ServerSelectionListAccessor.getTHREAD_POOL().submit(() -> {
                    try {
                        screen.getPinger().pingServer(server, () -> client.execute(serverEntry::updateServerList), () -> {
                            server.setState(server.protocol == SharedConstants.getCurrentVersion()./*? if >=1.21.6 {*/protocolVersion/*?} else {*//*getProtocolVersion*//*?}*/() ? ServerData.State.SUCCESSFUL : ServerData.State.INCOMPATIBLE);
                            client.execute(((ServerSelectionListMixin.ServerEntryAccessor) serverEntry)::invokeRefreshStatus);
                        //? if >=1.21.11 {
                        }, EventLoopGroupHolder.remote(client.options.useNativeTransport()));
                        //?} else {
                        /*});
                        *///?}
                    } catch (UnknownHostException e) {
                        server.setState(ServerData.State.UNREACHABLE);
                        server.motd = ServerSelectionListAccessor.getCANT_RESOLVE_TEXT();
                        client.execute(((ServerSelectionListMixin.ServerEntryAccessor) serverEntry)::invokeRefreshStatus);
                    } catch (Exception e) {
                        server.setState(ServerData.State.UNREACHABLE);
                        server.motd = ServerSelectionListAccessor.getCANT_CONNECT_TEXT();
                        client.execute(((ServerSelectionListMixin.ServerEntryAccessor) serverEntry)::invokeRefreshStatus);
                    }
                });
            }

            byte[] currentIconBytes = server.getIconBytes();
            if (!Arrays.equals(currentIconBytes, ((ServerSelectionListMixin.ServerEntryAccessor) serverEntry).getLastIconBytes())) {
                if (((ServerSelectionListMixin.ServerEntryAccessor) serverEntry).invokeUploadServerIcon(currentIconBytes)) {
                    ((ServerSelectionListMixin.ServerEntryAccessor) serverEntry).setLastIconBytes(currentIconBytes);
                } else {
                    server.setIconBytes(null);
                    serverEntry.updateServerList();
                }
            }
        }
    }

    /**
     * Handles mouse clicks for this folder.
     * <p>
     * Calls mouse click on {@link #buttonMoveInto} and {@link AbstractMultiplayerEntry#mouseClicked(MouseButtonEvent, boolean)}.
     */
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (buttonMoveInto.mouseClicked(event, doubleClick)) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
