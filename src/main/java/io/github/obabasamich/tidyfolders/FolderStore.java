package io.github.obabasamich.tidyfolders;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Reads and writes the folder files of the world and server screens, {@code organizable_worlds.dat} and
 * {@code organizable_servers.dat}. The names and format are the ones Folders! used, so existing folders keep working.
 * <p>
 * Before a file is replaced, a copy of it goes to {@code tidyfolders_backups/}, named with the time, unless the newest
 * backup already holds the same bytes or is less than {@link #BACKUP_INTERVAL} old: every move is a save, so a backup
 * per save would push the older ones out within seconds. The first save of a session backs up the file as it was before,
 * and {@code .dat_old} always holds the previous save. The newest {@link #KEEP_BACKUPS} backups of each file are kept.
 */
public final class FolderStore {
    public static final String WORLDS = "organizable_worlds";
    public static final String SERVERS = "organizable_servers";
    public static final String BACKUP_DIR = "tidyfolders_backups";
    public static final int KEEP_BACKUPS = 20;
    public static final Duration BACKUP_INTERVAL = Duration.ofMinutes(5);
    // Sorts in time order as text
    private static final DateTimeFormatter BACKUP_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss-SSS");
    private static final int STAMP_LENGTH = "yyyy-MM-dd_HH-mm-ss-SSS".length();

    private FolderStore() {
    }

    public static @Nullable CompoundTag read(Path gameDir, String name) throws IOException {
        return NbtIo.read(gameDir.resolve(name + ".dat"));
    }

    /**
     * Backs up the current file, then writes to a temporary file and swaps it in, keeping the previous file as
     * {@code .dat_old} like Folders! did.
     */
    public static void write(Path gameDir, String name, CompoundTag tag) throws IOException {
        write(gameDir, name, tag, LocalDateTime.now());
    }

    static void write(Path gameDir, String name, CompoundTag tag, LocalDateTime now) throws IOException {
        Path file = gameDir.resolve(name + ".dat");
        try {
            if (isBackupDue(gameDir, name, now)) {
                backup(gameDir, name, now);
            }
        } catch (IOException e) {
            // A failed backup must not lose the change itself; the .dat_old copy is still made
            TidyFolders.LOGGER.warn("Failed to back up {}", file, e);
        }
        Path tempFile = Files.createTempFile(gameDir, name, ".dat");
        NbtIo.write(tag, tempFile);
        Util.safeReplaceFile(file, tempFile, gameDir.resolve(name + ".dat_old"));
    }

    /**
     * Whether the newest backup is older than {@link #BACKUP_INTERVAL}, going by the time in its name.
     */
    static boolean isBackupDue(Path gameDir, String name, LocalDateTime now) throws IOException {
        Path backupDir = gameDir.resolve(BACKUP_DIR);
        if (!Files.isDirectory(backupDir)) {
            return true;
        }
        List<Path> backups = backups(backupDir, name);
        if (backups.isEmpty()) {
            return true;
        }
        String file = backups.getLast().getFileName().toString();
        String stamp = file.substring(name.length() + 1, name.length() + 1 + STAMP_LENGTH);
        try {
            return !LocalDateTime.parse(stamp, BACKUP_TIME).plus(BACKUP_INTERVAL).isAfter(now);
        } catch (DateTimeParseException e) {
            return true;
        }
    }

    /**
     * Copies the current file into the backup folder, never replacing a file there.
     *
     * @return the new backup, or null if there was nothing new to back up
     */
    static @Nullable Path backup(Path gameDir, String name, LocalDateTime now) throws IOException {
        Path file = gameDir.resolve(name + ".dat");
        if (!Files.isRegularFile(file)) {
            return null;
        }
        Path backupDir = gameDir.resolve(BACKUP_DIR);
        Files.createDirectories(backupDir);
        List<Path> backups = backups(backupDir, name);
        if (!backups.isEmpty() && Files.mismatch(file, backups.getLast()) == -1) {
            return null;
        }
        String stamp = name + "_" + BACKUP_TIME.format(now);
        Path target = backupDir.resolve(stamp + ".dat");
        for (int i = 2; ; i++) {
            try {
                Files.copy(file, target);
                break;
            } catch (FileAlreadyExistsException e) {
                target = backupDir.resolve(stamp + "_" + i + ".dat");
            }
        }
        backups.add(target);
        for (int i = 0; i < backups.size() - KEEP_BACKUPS; i++) {
            Files.deleteIfExists(backups.get(i));
        }
        return target;
    }

    /**
     * The backups of one file, oldest first.
     */
    static List<Path> backups(Path backupDir, String name) throws IOException {
        List<Path> backups = new ArrayList<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(backupDir, name + "_*.dat")) {
            files.forEach(backups::add);
        }
        backups.sort(Comparator.comparing(path -> path.getFileName().toString()));
        return backups;
    }
}
