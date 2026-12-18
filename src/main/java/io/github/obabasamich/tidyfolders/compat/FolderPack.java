//? if <1.21.9 {
/*package io.github.obabasamich.tidyfolders.compat;

import net.minecraft.client.gui.screens.packs.PackSelectionModel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;

// Before 1.21.9 every row of a pack list is a pack entry, so a folder row is built on a pack that does nothing
public record FolderPack(Component title) implements PackSelectionModel.Entry {
    @Override
    public ResourceLocation getIconTexture() {
        return ResourceLocation.withDefaultNamespace("textures/misc/unknown_pack.png");
    }

    @Override
    public PackCompatibility getCompatibility() {
        return PackCompatibility.COMPATIBLE;
    }

    @Override
    public String getId() {
        return "";
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public Component getDescription() {
        return Component.empty();
    }

    @Override
    public PackSource getPackSource() {
        return PackSource.DEFAULT;
    }

    @Override
    public boolean isFixedPosition() {
        return true;
    }

    @Override
    public boolean isRequired() {
        return false;
    }

    @Override
    public void select() {
    }

    @Override
    public void unselect() {
    }

    @Override
    public void moveUp() {
    }

    @Override
    public void moveDown() {
    }

    @Override
    public boolean isSelected() {
        return false;
    }

    @Override
    public boolean canSelect() {
        return false;
    }

    @Override
    public boolean canUnselect() {
        return false;
    }

    @Override
    public boolean canMoveUp() {
        return false;
    }

    @Override
    public boolean canMoveDown() {
        return false;
    }
}
*///?}
