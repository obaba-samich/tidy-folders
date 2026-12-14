package io.github.obabasamich.tidyfolders;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public class FolderStoreTest {
    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 14, 12, 0, 0);

    private static CompoundTag tag(String value) {
        CompoundTag tag = new CompoundTag();
        tag.putString("name", value);
        return tag;
    }

    private static List<Path> backups(Path gameDir) throws IOException {
        return FolderStore.backups(gameDir.resolve(FolderStore.BACKUP_DIR), FolderStore.WORLDS);
    }

    @Test
    void firstWriteMakesNoBackup(@TempDir Path gameDir) throws IOException {
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("a"), TIME);
        Assertions.assertEquals("a", FolderStore.read(gameDir, FolderStore.WORLDS).getStringOr("name", ""));
        Assertions.assertFalse(Files.exists(gameDir.resolve(FolderStore.BACKUP_DIR)));
    }

    @Test
    void writeBacksUpThePreviousFile(@TempDir Path gameDir) throws IOException {
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("a"), TIME);
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("b"), TIME.plusSeconds(1));
        List<Path> backups = backups(gameDir);
        Assertions.assertEquals(1, backups.size());
        Assertions.assertEquals("organizable_worlds_2026-12-14_12-00-01-000.dat", backups.getFirst().getFileName().toString());
        Assertions.assertEquals(-1, Files.mismatch(backups.getFirst(), gameDir.resolve("organizable_worlds.dat_old")));
        Assertions.assertEquals("b", FolderStore.read(gameDir, FolderStore.WORLDS).getStringOr("name", ""));
    }

    @Test
    void sameContentIsBackedUpOnce(@TempDir Path gameDir) throws IOException {
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("a"), TIME);
        for (int i = 1; i <= 5; i++) {
            FolderStore.write(gameDir, FolderStore.WORLDS, tag("a"), TIME.plusSeconds(i));
        }
        Assertions.assertEquals(1, backups(gameDir).size());
    }

    @Test
    void quickSavesShareOneBackup(@TempDir Path gameDir) throws IOException {
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("a"), TIME);
        for (int i = 1; i <= 30; i++) {
            FolderStore.write(gameDir, FolderStore.WORLDS, tag("v" + i), TIME.plusSeconds(i));
        }
        List<Path> backups = backups(gameDir);
        // The state before the burst of saves is the one kept; .dat_old holds the one before the last save
        Assertions.assertEquals(1, backups.size());
        Assertions.assertEquals("a", tagIn(backups.getFirst()));
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("later"), TIME.plus(FolderStore.BACKUP_INTERVAL).plusSeconds(1));
        Assertions.assertEquals(2, backups(gameDir).size());
        Assertions.assertEquals("v30", tagIn(backups(gameDir).getLast()));
    }

    @Test
    void neverReplacesABackup(@TempDir Path gameDir) throws IOException {
        // Two backups in the same millisecond get different names
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("a"), TIME);
        FolderStore.backup(gameDir, FolderStore.WORLDS, TIME);
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("b"), TIME);
        FolderStore.backup(gameDir, FolderStore.WORLDS, TIME);
        List<Path> backups = backups(gameDir);
        Assertions.assertEquals(2, backups.size());
        Assertions.assertEquals("a", tagIn(backups.get(0)));
        Assertions.assertEquals("b", tagIn(backups.get(1)));
    }

    @Test
    void keepsTheNewestBackups(@TempDir Path gameDir) throws IOException {
        for (int i = 0; i < FolderStore.KEEP_BACKUPS + 6; i++) {
            FolderStore.write(gameDir, FolderStore.WORLDS, tag("v" + i), TIME.plusMinutes(10L * i));
        }
        List<Path> backups = backups(gameDir);
        Assertions.assertEquals(FolderStore.KEEP_BACKUPS, backups.size());
        // The newest backup holds the second to last write, the oldest kept one the ones before it
        Assertions.assertEquals("v" + (FolderStore.KEEP_BACKUPS + 4), tagIn(backups.getLast()));
        Assertions.assertEquals("v5", tagIn(backups.getFirst()));
    }

    @Test
    void serverBackupsAreSeparate(@TempDir Path gameDir) throws IOException {
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("a"), TIME);
        FolderStore.write(gameDir, FolderStore.WORLDS, tag("b"), TIME.plusSeconds(1));
        FolderStore.write(gameDir, FolderStore.SERVERS, tag("x"), TIME.plusSeconds(2));
        FolderStore.write(gameDir, FolderStore.SERVERS, tag("y"), TIME.plusSeconds(3));
        Assertions.assertEquals(1, backups(gameDir).size());
        Assertions.assertEquals(1, FolderStore.backups(gameDir.resolve(FolderStore.BACKUP_DIR), FolderStore.SERVERS).size());
    }

    private static String tagIn(Path backup) throws IOException {
        Path dir = Files.createTempDirectory("tidyfolders-read");
        Files.copy(backup, dir.resolve("t.dat"));
        return FolderStore.read(dir, "t").getStringOr("name", "");
    }
}
