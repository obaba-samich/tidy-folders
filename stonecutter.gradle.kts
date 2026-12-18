plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom") version "1.19.7" apply false
    id("net.fabricmc.fabric-loom-remap") version "1.19.7" apply false
    id("net.neoforged.moddev") version "2.0.150" apply false
    id("net.minecraftforge.gradle") version "7.0.17" apply false
}

stonecutter active "26.3-fabric"

stonecutter parameters {
    // //? if fabric, //? if neoforge, //? if forge
    constants.match(node.metadata.project.substringAfterLast('-'), "fabric", "neoforge", "forge")

    // The source is written for 26.3; these turn names back for older versions and forward for newer ones
    // Input events came in 1.21.9: before that, handlers take plain numbers and build our stand-in events
    // Selection lists became scroll areas in 1.21.4
    replacements.string(current.parsed >= "1.21.4") {
        replace("list.clampScrollAmount();", "list.refreshScrollAmount();")
    }
    // NBT getters with a fallback came in 1.21.5; before that a missing key reads as empty, 0 or false
    replacements.string(current.parsed >= "1.21.5") {
        replace(".getString(\"name\")", ".getStringOr(\"name\", \"\")")
        replace(".getString(\"type\")", ".getStringOr(\"type\", \"\")")
        replace(".getString(\"ip\")", ".getStringOr(\"ip\", \"\")")
        replace(".getLong(\"lastPlayed\")", ".getLongOr(\"lastPlayed\", 0)")
        replace(".getList(\"entries\", 10)", ".getListOrEmpty(\"entries\")")
        replace(".getCompound(i)", ".getCompoundOrEmpty(i)")
        replace(".getBoolean(\"current\")", ".getBooleanOr(\"current\", false)")
        replace(".getBoolean(\"type\")", ".getBooleanOr(\"type\", false)")
        replace(".getBoolean(\"hidden\")", ".getBooleanOr(\"hidden\", false)")
    }
    replacements.string(current.parsed >= "1.21.9") {
        replace("import io.github.obabasamich.tidyfolders.compat.MouseButtonEvent;", "import net.minecraft.client.input.MouseButtonEvent;")
        replace("import io.github.obabasamich.tidyfolders.compat.KeyEvent;", "import net.minecraft.client.input.KeyEvent;")
        replace("import io.github.obabasamich.tidyfolders.compat.CharacterEvent;", "import net.minecraft.client.input.CharacterEvent;")
        replace("public boolean mouseClicked(double tfX, double tfY, int tfButton) { boolean doubleClick = false; MouseButtonEvent event = new MouseButtonEvent(tfX, tfY, tfButton);", "public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {")
        replace("public boolean mouseDragged(double tfX, double tfY, int tfButton, double dx, double dy) { MouseButtonEvent event = new MouseButtonEvent(tfX, tfY, tfButton);", "public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {")
        replace("public boolean mouseReleased(double tfX, double tfY, int tfButton) { MouseButtonEvent event = new MouseButtonEvent(tfX, tfY, tfButton);", "public boolean mouseReleased(MouseButtonEvent event) {")
        replace("public boolean keyPressed(int tfKey, int tfScancode, int tfModifiers) { KeyEvent event = new KeyEvent(tfKey, tfScancode, tfModifiers);", "public boolean keyPressed(KeyEvent event) {")
        replace("private void tidyfolders_keyPressed(int tfKey, int tfScancode, int tfModifiers, CallbackInfoReturnable<Boolean> cir) { KeyEvent event = new KeyEvent(tfKey, tfScancode, tfModifiers);", "private void tidyfolders_keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {")
        replace("public boolean charTyped(char tfChar, int tfModifiers) { CharacterEvent event = new CharacterEvent(tfChar, tfModifiers);", "public boolean charTyped(CharacterEvent event) {")
        replace(".mouseClicked(event.x(), event.y(), event.button())", ".mouseClicked(event, doubleClick)")
        replace(".mouseDragged(event.x(), event.y(), event.button(), dx, dy)", ".mouseDragged(event, dx, dy)")
        replace(".mouseReleased(event.x(), event.y(), event.button())", ".mouseReleased(event)")
        replace(".keyPressed(event.key(), event.scancode(), event.modifiers())", ".keyPressed(event)")
        replace(".charTyped((char) event.codepoint(), event.modifiers())", ".charTyped(event)")
        replace(".onPress()", ".onPress(event)")
        // Before 1.21.9 every row of a pack list is a PackEntry
        replace("TransferableSelectionList.PackEntry", "TransferableSelectionList.Entry")
        replace("ensureVisible(", "scrollToEntry(")
        replace("net.minecraft.client.gui.screens.Screen.hasShiftDown()", "Minecraft.getInstance().hasShiftDown()")
        replace(".sprite(TidyFolders.OPTIONS_BUTTON_ENABLED, 20, 20)", ".sprite(new WidgetSprites(TidyFolders.OPTIONS_BUTTON_ENABLED, TidyFolders.OPTIONS_BUTTON_DISABLED, TidyFolders.OPTIONS_BUTTON_FOCUSED), 20, 20)")
    }
    // WorldListEntry is an inner class of WorldSelectionList, except in 1.21.9 and 1.21.10
    replacements.string(current.parsed >= "1.21.11" || current.parsed < "1.21.9") {
        replace("new WorldSelectionList.WorldListEntry(", "((WorldSelectionList) (Object) this).new WorldListEntry(")
    }
    replacements.string(current.parsed >= "1.21.11") {
        replace("import io.github.obabasamich.tidyfolders.compat.SelectableEntry;", "import net.minecraft.client.gui.components.SelectableEntry;")
        replace("ResourceLocation", "Identifier")
        replace("import net.minecraft.Util;", "import net.minecraft.util.Util;")
    }
    replacements.string(current.parsed >= "26.1") {
        // Overlapping renames don't combine, so the screen render signatures are spelled out whole
        replace("void render(GuiGraphics graphics", "void extractRenderState(GuiGraphicsExtractor graphics")
        replace("void render(GuiGraphics context", "void extractRenderState(GuiGraphicsExtractor context")
        replace("GuiGraphics;", "GuiGraphicsExtractor;")
        replace("GuiGraphics graphics", "GuiGraphicsExtractor graphics")
        replace("GuiGraphics context", "GuiGraphicsExtractor context")
        replace("graphics.drawString(", "graphics.text(")
        replace("graphics.drawCenteredString(", "graphics.centeredText(")
        replace(".renderOutline(", ".outline(")
        replace("context.drawString(", "context.text(")
        replace("context.drawCenteredString(", "context.centeredText(")
        replace(".render(context", ".extractRenderState(context")
        replace(".render(graphics", ".extractRenderState(graphics")
        replace("void renderContent(", "void extractContent(")
        replace("\"renderContent\"", "\"extractContent\"")
    }
    replacements.string(current.parsed >= "26.2") {
        replace("minecraft.setScreen(", "minecraft.gui.setScreen(")
        replace("getInstance().setScreen(", "getInstance().gui.setScreen(")
        replace("minecraft.screen;", "minecraft.gui.screen();")
        replace("getInstance().screen", "getInstance().gui.screen()")
        replace("minecraft.getToastManager()", "minecraft.gui.toastManager()")
        replace("getInstance().getToastManager()", "getInstance().gui.toastManager()")
    }
    replacements.string(current.parsed >= "26.4") {
        replace("forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F)", "forUI(SoundEvents.UI_BUTTON_CLICK)")
        replace("import net.minecraft.client.renderer.RenderPipelines;", "import net.minecraft.client.gui.GuiPipeline;")
        replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
    }
}
