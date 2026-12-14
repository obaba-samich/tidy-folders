package io.github.obabasamich.tidyfolders;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads and writes the folder files of the world and server screens, {@code organizable_worlds.dat} and
 * {@code organizable_servers.dat}. The names and format are the ones Folders! used, so existing folders keep working.
 */
public final class FolderStore {
    public static final String WORLDS = "organizable_worlds";
    public static final String SERVERS = "organizable_servers";

    private FolderStore() {
    }

    public static @Nullable CompoundTag read(Path gameDir, String name) throws IOException {
        return NbtIo.read(gameDir.resolve(name + ".dat"));
    }

    /**
     * Writes to a temporary file first and swaps it in, keeping the previous file as {@code .dat_old}.
     */
    public static void write(Path gameDir, String name, CompoundTag tag) throws IOException {
        Path tempFile = Files.createTempFile(gameDir, name, ".dat");
        NbtIo.write(tag, tempFile);
        Util.safeReplaceFile(gameDir.resolve(name + ".dat"), tempFile, gameDir.resolve(name + ".dat_old"));
    }
}
