package io.github.obabasamich.tidyfolders.gui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.CommonLayouts;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * Asks for the name of a new resource pack folder. Laid out like the edit screen of the world and server folders.
 */
public class FolderNameScreen extends Screen {
    private final Screen parent;
    private final Consumer<String> create;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 33, 60);
    private EditBox nameField;
    private Button doneButton;

    public FolderNameScreen(Screen parent, Consumer<String> create) {
        super(Component.translatable("tidyfolders:entry.new", Component.translatable("tidyfolders:folder.folder")));
        this.parent = parent;
        this.create = create;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(getTitle(), font);
        Component label = Component.translatable("tidyfolders:entry.enterName", Component.translatable("tidyfolders:folder.folder")).withColor(0xFFA0A0A0);
        nameField = new EditBox(font, 200, 20, label);
        nameField.setMaxLength(128);
        nameField.setValue(Component.translatable("tidyfolders:entry.new", Component.translatable("tidyfolders:folder.folder")).getString());
        nameField.setResponder(name -> doneButton.active = isValid(name));
        layout.addToContents(CommonLayouts.labeledElement(font, nameField, label));
        LinearLayout footer = layout.addToFooter(LinearLayout.vertical().spacing(4));
        doneButton = footer.addChild(Button.builder(CommonComponents.GUI_DONE, _ -> done()).width(200).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, _ -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
        setInitialFocus(nameField);
    }

    // Folder names can't contain path separators or be . and ..
    private static boolean isValid(String name) {
        String cleaned = name.strip();
        return !cleaned.isEmpty() && !cleaned.equals(".") && !cleaned.equals("..") && !cleaned.contains("/") && !cleaned.contains("\\");
    }

    private void done() {
        if (isValid(nameField.getValue())) {
            create.accept(nameField.getValue().strip());
        }
        onClose();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (doneButton.active && (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)) {
            done();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
