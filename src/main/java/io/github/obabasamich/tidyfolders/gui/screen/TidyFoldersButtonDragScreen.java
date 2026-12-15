package io.github.obabasamich.tidyfolders.gui.screen;

import io.github.obabasamich.tidyfolders.gui.Draw;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.option.BothSuppliableIntSliderCallbacks;
import io.github.obabasamich.tidyfolders.option.TidyFoldersOptions;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TidyFoldersButtonDragScreen extends Screen {
    private static final Identifier MENU_LIST_BACKGROUND_TEXTURE = Identifier.withDefaultNamespace("textures/gui/menu_list_background.png");
    private static final Identifier INWORLD_MENU_LIST_BACKGROUND_TEXTURE = Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");
    private static final int HEADER_HEIGHT = 33;
    private static final int FOOTER_HEIGHT = 60;

    private final Screen parent;
    private final TidyFoldersOptions options = TidyFolders.getInstance().options;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, HEADER_HEIGHT, FOOTER_HEIGHT);
    private final List<Button> draggableButtons = new ArrayList<>();

    private double mouseClickRelativeX;
    private double mouseClickRelativeY;

    public TidyFoldersButtonDragScreen(Screen parent) {
        super(Component.translatable("tidyfolders:options.buttonDrag"));
        this.parent = parent;
    }

    public Screen getParent() {
        return parent;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);

        draggableButtons.add(addRenderableWidget(Button.builder(Component.nullToEmpty("←"), unused -> {}).bounds(options.backButtonX.get(), options.backButtonY.get(), 20, 20).build()));
        draggableButtons.add(addRenderableWidget(Button.builder(Component.nullToEmpty("←+"), unused -> {}).bounds(options.moveEntryBackButtonX.get(), options.moveEntryBackButtonY.get(), 20, 20).tooltip(TidyFolders.MOVE_ENTRY_BACK_TOOLTIP).build()));
        draggableButtons.add(addRenderableWidget(Button.builder(Component.nullToEmpty("+"), unused -> {}).bounds(options.getValue(options.newFolderButtonX), options.newFolderButtonY.get(), 20, 20).build()));

        SpriteIconButton buttonOptions = addRenderableWidget(SpriteIconButton.builder(Component.translatable("tidyfolders:options.optionsButton"), unused -> {}, true)
                .size(20, 20)
                .sprite(new WidgetSprites(
                        TidyFolders.OPTIONS_BUTTON_ENABLED,
                        TidyFolders.OPTIONS_BUTTON_DISABLED,
                        TidyFolders.OPTIONS_BUTTON_FOCUSED
                ), 20, 20)
                .build()
        );
        buttonOptions.setPosition(options.getValue(options.optionsButtonX), options.optionsButtonY.get());
        draggableButtons.add(buttonOptions);
        draggableButtons.add(addRenderableWidget(Button.builder(Component.nullToEmpty("✎"), unused -> {}).bounds(options.getValue(options.editButtonX), options.editButtonY.get(), 20, 20).build()));

        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, unused -> onClose()).width(200).build());

        layout.visitWidgets(this::addRenderableWidget);
        layout.arrangeElements();
    }

    @Override
    // 26.4 passes only the graphics, which knows the mouse and frame time
    //? if >=26.4 {
    /*public void extractRenderState(GuiGraphicsExtractor graphics) { int mouseX = graphics.mouseX(), mouseY = graphics.mouseY(); float partialTicks = graphics.partialTicks();
    *///?} else {
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
    //?}
        Draw.texture(graphics, minecraft.level == null ? MENU_LIST_BACKGROUND_TEXTURE : INWORLD_MENU_LIST_BACKGROUND_TEXTURE, 0, layout.getHeaderHeight(), width, height - layout.getFooterHeight(), width, height - layout.getHeaderHeight() - layout.getFooterHeight(), 32, 32);
        Draw.texture(graphics, minecraft.level == null ? Screen.HEADER_SEPARATOR : TidyFolders.INWORLD_HEADER_SEPARATOR, 0, layout.getHeaderHeight() - 2, 0, 0, width, 2, 32, 2);
        Draw.texture(graphics, minecraft.level == null ? Screen.FOOTER_SEPARATOR : TidyFolders.INWORLD_FOOTER_SEPARATOR, 0, height - layout.getFooterHeight(), 0, 0, width, 2, 32, 2);

        // 26.4 passes only the graphics, which knows the mouse and frame time
        //? if >=26.4 {
        /*super.extractRenderState(graphics);
        *///?} else {
        super.extractRenderState(graphics, mouseX, mouseY, partialTicks);
        //?}
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        Optional<GuiEventListener> element = getChildAt(event.x(), event.y());
        if (element.isPresent() && element.get() instanceof Button button && draggableButtons.contains(button)) {
            mouseClickRelativeX = event.x() - button.getX();
            mouseClickRelativeY = event.y() - button.getY();
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (getFocused() instanceof Button button && draggableButtons.contains(button)) {
            int x = (int) Math.clamp(event.x() - mouseClickRelativeX, 0, width - button.getWidth());
            int y = (int) Math.clamp(event.y() - mouseClickRelativeY, 0, height - button.getHeight());

            button.setPosition(x, y);
            if (button == draggableButtons.get(0)) {
                setOption(options.backButtonX, x);
                setOption(options.backButtonY, y);
            } else if (button == draggableButtons.get(1)) {
                setOption(options.moveEntryBackButtonX, x);
                setOption(options.moveEntryBackButtonY, y);
            } else if (button == draggableButtons.get(2)) {
                setOption(options.newFolderButtonX, x);
                setOption(options.newFolderButtonY, y);
            } else if (button == draggableButtons.get(3)) {
                setOption(options.optionsButtonX, x);
                setOption(options.optionsButtonY, y);
            } else if (button == draggableButtons.get(4)) {
                setOption(options.editButtonX, x);
                setOption(options.editButtonY, y);
            }
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    private void setOption(OptionInstance<Integer> option, int value) {
        if (option.values() instanceof BothSuppliableIntSliderCallbacks bothSuppliableCallbacks) {
            option.set(bothSuppliableCallbacks.displayValueParser().apply(String.valueOf(value)));
        } else {
            option.set(value);
        }
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void removed() {
        options.save();
    }
}
