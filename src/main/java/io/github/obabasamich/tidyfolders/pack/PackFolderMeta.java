package io.github.obabasamich.tidyfolders.pack;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.gui.FolderColor;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * The folder.json of a resource pack folder. Recursive Resources, Pack Manager and Organize read its "icon"; Tidy
 * Folders adds "color". Other keys are kept as they are.
 */
public final class PackFolderMeta {
    public static final String FILE = "folder.json";
    private static final String ICON_PREFIX = "folder-icon";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private PackFolderMeta() {
    }

    public static JsonObject read(Path folder) {
        Path file = folder.resolve(FILE);
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                if (JsonParser.parseReader(reader) instanceof JsonObject json) {
                    return json;
                }
            } catch (IOException | JsonParseException e) {
                TidyFolders.LOGGER.warn("Failed to read pack folder meta {}", file, e);
            }
        }
        return new JsonObject();
    }

    /**
     * Writes through a temporary file, so a crash never leaves half a file. Removes the file once nothing is left in it.
     */
    public static void write(Path folder, JsonObject json) throws IOException {
        Path file = folder.resolve(FILE);
        if (json.isEmpty()) {
            Files.deleteIfExists(file);
            return;
        }
        Path temp = Files.createTempFile(folder, ".folder", ".json.tmp");
        try {
            Files.writeString(temp, GSON.toJson(json));
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public static int color(Path folder) {
        JsonElement color = read(folder).get("color");
        return color != null && color.isJsonPrimitive() ? FolderColor.parse(color.getAsString()) : FolderColor.NONE;
    }

    public static void setColor(Path folder, int color) throws IOException {
        JsonObject json = read(folder);
        if (color == FolderColor.NONE) {
            json.remove("color");
        } else {
            json.addProperty("color", FolderColor.toHex(color));
        }
        write(folder, json);
    }

    /**
     * Copies a picture into the folder as its icon, under a new name so nothing in the folder is replaced.
     */
    public static void setIcon(Path folder, Path picture) throws IOException {
        Path target = folder.resolve(ICON_PREFIX + ".png");
        for (int i = 2; Files.exists(target); i++) {
            target = folder.resolve(ICON_PREFIX + "-" + i + ".png");
        }
        Files.copy(picture, target);
        JsonObject json = read(folder);
        json.addProperty("icon", target.getFileName().toString());
        write(folder, json);
    }

    /**
     * Stops using the chosen icon. The picture stays in the folder; an icon.png of the folder's own still shows.
     */
    public static void clearIcon(Path folder) throws IOException {
        JsonObject json = read(folder);
        json.remove("icon");
        write(folder, json);
    }

    /**
     * Whether a file in a folder belongs to the folder itself rather than being a pack: its folder.json and icons.
     */
    public static boolean isMetaFile(Path file) {
        String name = file.getFileName().toString();
        return name.equals(FILE) || name.equals("icon.png") || name.startsWith(ICON_PREFIX) && name.endsWith(".png");
    }
}
