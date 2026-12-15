package io.github.obabasamich.tidyfolders.gui.screen;

import io.github.obabasamich.tidyfolders.gui.Draw;
import com.google.common.collect.ImmutableList;
import io.github.obabasamich.tidyfolders.TidyFolders;
import io.github.obabasamich.tidyfolders.option.TidyFoldersOptions;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

public class TidyFoldersButtonOptionsScreen extends OptionsSubScreen {
    private static final Identifier MENU_LIST_BACKGROUND_TEXTURE = Identifier.withDefaultNamespace("textures/gui/menu_list_background.png");
    private static final Identifier INWORLD_MENU_LIST_BACKGROUND_TEXTURE = Identifier.withDefaultNamespace("textures/gui/inworld_menu_list_background.png");
    private static final int MARGIN_TOP = 46;
    private static final int ROW_HEIGHT = 34;
    /**
     * {@code 'X:'} text used in front of text field options.
     */
    private static final Component X_COLON = Options.genericValueLabel(TidyFoldersOptions.X, Component.nullToEmpty(""));
    /**
     * {@code 'Y:'} text used in front of text field options.
     */
    private static final Component Y_COLON = Options.genericValueLabel(TidyFoldersOptions.Y, Component.nullToEmpty(""));
    /**
     * The {@link TidyFoldersOptions} instance used for loading, storing, and saving the options.
     */
    private final TidyFoldersOptions modOptions;
    /**
     * The reset buttons ordered by row.
     */
    private List<Button> resetButtons;

    public TidyFoldersButtonOptionsScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable("tidyfolders:options.buttonOptions"));
        modOptions = TidyFolders.getInstance().options;
    }

    /**
     * Gets the parent screen.
     * Public for {@link TidyFoldersOptions} to access potential
     * {@link net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen MultiplayerScreen} and
     * {@link net.minecraft.client.gui.screens.worldselection.SelectWorldScreen SelectWorldScreen} instances.
     *
     * @return the parent screen
     */
    public Screen getParent() {
        return lastScreen;
    }

    /**
     * Initializes the body of the screen.
     * Creates option buttons and reset buttons row by row.
     * Adds the reset buttons to {@link #resetButtons}.
     */
    @Override
    protected void addContents() {
        int i = 0;
        ImmutableList.Builder<Button> resetButtonsBuilder = ImmutableList.builderWithExpectedSize(TidyFoldersOptions.KEYS.length);
        for (List<Pair<String, OptionInstance<?>>> optionRow : modOptions.optionsArray) {
            int j = 0;
            int y = MARGIN_TOP + i * ROW_HEIGHT;
            for (Pair<String, OptionInstance<?>> namedOption : optionRow) {
                int x = width / 2 - 155 + j * 135;
                addRenderableWidget(namedOption.value().createButton(options, x, y, 125));
                j++;
            }
            Button resetButton = Button.builder(Component.translatable("controls.reset"), unused -> {
                TidyFoldersOptions.reset(optionRow);
                Minecraft.getInstance().gui.setScreen(new TidyFoldersButtonOptionsScreen(lastScreen));
            }).bounds(width / 2 - 155 + j * 135, y, 40, 20).build();
            resetButtonsBuilder.add(resetButton);
            addRenderableWidget(resetButton);
            if (++i == TidyFoldersOptions.KEYS.length) {
                break;
            }
        }
        resetButtons = resetButtonsBuilder.build();
        modOptions.updateResetButtons();
    }

    /**
     * Adds the option buttons.
     * Overridden to do nothing since the buttons are added in {@link #init()} due to the custom layout.
     */
    @Override
    protected void addOptions() {}

    /**
     * Initializes the footer of the screen.
     * Creates button type button and done button in the footer.
     */
    @Override
    protected void addFooter() {
        GridLayout gridWidget = new GridLayout().columnSpacing(10);
        GridLayout.RowHelper adder = gridWidget.createRowHelper(2);
        adder.addChild(modOptions.buttonType.createButton(options));
        adder.addChild(Button.builder(CommonComponents.GUI_DONE, unused -> {
            modOptions.save();
            minecraft.gui.setScreen(lastScreen);
        }).build());
        gridWidget.arrangeElements();
        layout.addToFooter(gridWidget);
    }

    /**
     * Renders the screen.
     * Draws the title and option titles. Then, draws the {@code 'X:'} and {@code 'Y:'} text if text fields are being used.
     * Finally, draws the buttons with {@link Screen#extractRenderState(GuiGraphicsExtractor, int, int, float) super.extractRenderState(GuiGraphicsExtractor, int, int, float)}.
     *
     * @param context the draw context
     * @param mouseX  the x position of the mouse
     * @param mouseY  the y position of the mouse
     * @param delta   the time between ticks
     */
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
        int i = 0;
        for (String key : TidyFoldersOptions.KEYS) {
            graphics.centeredText(font, Component.translatable(key), width / 2, MARGIN_TOP - 10 + i, 0xFFFFFFFF);
            i += ROW_HEIGHT;
        }
        if (modOptions.buttonType.get()) {
            for (i = 0; i < TidyFoldersOptions.KEYS.length; i++) {
                int y = MARGIN_TOP + i * ROW_HEIGHT;
                int x = width / 2 - 155;
                graphics.text(font, X_COLON, x + 5, y + 6, 0xFFFFFFFF);
                x = width / 2 - 155 + 135;
                graphics.text(font, Y_COLON, x + 5, y + 6, 0xFFFFFFFF);
            }
        }
    }

    /**
     * Saves the options when closing the screen.
     */
    @Override
    public void removed() {
        modOptions.save();
    }

    /**
     * Updates the reset button at the given index with the given state.
     *
     * @param resetButtonIndex the index of the reset button to update
     * @param active           whether the reset button should be active
     */
    public void updateResetButton(int resetButtonIndex, boolean active) {
        resetButtons.get(resetButtonIndex).active = active;
    }
}
