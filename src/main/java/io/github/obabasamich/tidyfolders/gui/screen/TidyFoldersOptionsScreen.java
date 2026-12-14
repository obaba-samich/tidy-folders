package io.github.obabasamich.tidyfolders.gui.screen;

import io.github.obabasamich.tidyfolders.TidyFolders;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class TidyFoldersOptionsScreen extends Screen {
    private final Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);

    public TidyFoldersOptionsScreen(Screen parent) {
        super(Component.translatable("tidyfolders:options.title"));
        this.parent = parent;
    }

    public Screen getParent() {
        return parent;
    }

    @Override
    protected void init() {
        GridLayout gridWidget = new GridLayout().spacing(4);
        GridLayout.RowHelper adder = gridWidget.createRowHelper(2);
        adder.addChild(Button.builder(Component.translatable("tidyfolders:options.buttonDrag"), unused -> minecraft.gui.setScreen(new TidyFoldersButtonDragScreen(this))).width(98).build());
        adder.addChild(Button.builder(Component.translatable("tidyfolders:options.buttonOptions"), unused -> minecraft.gui.setScreen(new TidyFoldersButtonOptionsScreen(this))).width(98).build());
        adder.addChild(TidyFolders.getInstance().options.rememberFolder.createButton(minecraft.options, 0, 0, 200), 2);
        layout.addToContents(gridWidget);

        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, unused -> onClose()).width(200).build());

        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
    }

    @Override
    public void onClose() {
        TidyFolders.getInstance().options.save();
        minecraft.gui.setScreen(parent);
    }
}
