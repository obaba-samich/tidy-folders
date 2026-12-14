package io.github.obabasamich.tidyfolders.gui;

import io.github.obabasamich.tidyfolders.TidyFolders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
//? if >=26.3 {
import org.lwjgl.sdl.SDLDialog;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDL_DialogFileCallbackI;
import org.lwjgl.sdl.SDL_DialogFileFilter;
import org.lwjgl.system.MemoryUtil;
//?} else {
/*import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;
*///?}

import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * The system file dialog for picking a folder icon, used by the edit screens of all three screens.
 */
public final class IconPicker {
    //? if >=26.3 {
    private static final SDL_DialogFileFilter.Buffer PNG_FILTERS = SDL_DialogFileFilter.malloc(1)
            .name(MemoryUtil.memUTF8("PNG files"))
            .pattern(MemoryUtil.memUTF8("png"));
    //?}
    public static final SystemToast.SystemToastId SELECT_ICON = new SystemToast.SystemToastId();

    private IconPicker() {
    }

    /**
     * Opens the dialog. {@code picked} runs on the client thread with the chosen file; nothing runs if none was chosen.
     */
    public static void pick(Consumer<Path> picked) {
        Minecraft minecraft = Minecraft.getInstance();
        //? if >=26.3 {
        SDL_DialogFileCallbackI callback = (userdata, filelist, filter) -> {
            if (filelist == MemoryUtil.NULL) {
                TidyFolders.LOGGER.error("Failed to open file dialog: {}", SDLError.SDL_GetError());
                minecraft.execute(() -> toast("tidyfolders:entry.icon.selectFailed"));
                return;
            }
            long file = MemoryUtil.memGetAddress(filelist);
            if (file == MemoryUtil.NULL) {
                minecraft.execute(() -> toast("tidyfolders:entry.icon.selectedNone"));
                return;
            }
            Path path = Path.of(MemoryUtil.memUTF8(file));
            minecraft.execute(() -> picked.accept(path));
        };
        SDLDialog.SDL_ShowOpenFileDialog(callback, MemoryUtil.NULL, minecraft.getWindow().handle(), PNG_FILTERS, (CharSequence) null, false);
        //?} else {
        /*// Before 26.3 the game has no SDL: tinyfd blocks, so it runs on its own thread
        Thread thread = new Thread(() -> {
            String file;
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer filters = stack.mallocPointer(1);
                filters.put(stack.UTF8("*.png")).flip();
                file = TinyFileDialogs.tinyfd_openFileDialog(Component.translatable("tidyfolders:entry.icon").getString(), null, filters, "PNG files", false);
            } catch (Throwable t) {
                TidyFolders.LOGGER.error("Failed to open file dialog", t);
                minecraft.execute(() -> toast("tidyfolders:entry.icon.selectFailed"));
                return;
            }
            if (file == null) {
                minecraft.execute(() -> toast("tidyfolders:entry.icon.selectedNone"));
                return;
            }
            Path path = Path.of(file);
            minecraft.execute(() -> picked.accept(path));
        }, "Tidy Folders icon picker");
        thread.setDaemon(true);
        thread.start();
        *///?}
    }

    public static void toast(String key) {
        Minecraft.getInstance().gui.toastManager().addToast(new SystemToast(SELECT_ICON, Component.translatable(key), Component.empty()));
    }
}
